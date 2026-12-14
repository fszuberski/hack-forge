package com.fszuberski.venueops;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class VenueOpsTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Nested
    class BoxOffice {
        @Test
        void shouldMoveTheEntirePartyGivenThreeFreeSeats() throws Exception {
            // given: Friday's R1 owns floor seats three through five
            var path = "/v2/reservations/R1";

            // when: the desk moves the party to the end of the floor
            mvc.perform(post(path + "/move").contentType(APPLICATION_JSON)
                    .content("{\"section\":\"floor\",\"firstSeat\":18}")).andExpect(status().isOk());

            // then: a separate read sees the complete consecutive allocation
            mvc.perform(get(path)).andExpect(jsonPath("$.seats.length()").value(3))
                    .andExpect(jsonPath("$.seats[0].seatNumber").value(18))
                    .andExpect(jsonPath("$.seats[1].seatNumber").value(19))
                    .andExpect(jsonPath("$.seats[2].seatNumber").value(20));
        }

        @Test
        void shouldChangeOnlyTheGuestZoneGivenALegacyMove() throws Exception {
            // given: a guest pass and a seating reservation share a reference
            db.update("INSERT INTO guest_pass(reference, performance, zone) VALUES ('R5', 'fri', 'west')");
            var url = "/v1/reservations/R5/move";

            // when: a host transfers the pass to the east zone
            mvc.perform(post(url).contentType(APPLICATION_JSON).content("{\"zone\":\"east\"}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.zone").value("east"));

            // then: numbered seating remains a separate contract
            mvc.perform(get("/v2/reservations/R5")).andExpect(jsonPath("$.seats.length()").value(2))
                    .andExpect(jsonPath("$.seats[0].seatNumber").value(11))
                    .andExpect(jsonPath("$.seats[1].seatNumber").value(12));
        }

        @ParameterizedTest
        @CsvSource({"FAMILY,4250", "EARLY,4500", "OTHER,5000"})
        void shouldQuoteTwoFloorSeatsGivenAVoucher(String voucher, int total) throws Exception {
            // given: Friday floor seats cost 2500 cents before discounts
            var path = "/v2/programme/fri/quotes";

            // when: a visitor asks for the two-person price
            var quote = mvc.perform(get(path).param("section", "floor").param("seats", "2")
                    .param("voucher", voucher));

            // then: only recognised promotions reduce the price
            quote.andExpect(status().isOk()).andExpect(jsonPath("$.totalCents").value(total));
        }
    }

    @Nested
    class FrontOfHouse {
        @Test
        void shouldDenyReentryGivenAnExistingAdmission() throws Exception {
            // given: R6 entered at the north gate
            var path = "/gates/south/admissions/R6";

            // when: the same pass is scanned at the south gate
            var scan = mvc.perform(post(path));

            // then: the original gate record is preserved
            scan.andExpect(status().isConflict());
            assertThat(db.queryForObject("SELECT gate FROM admission WHERE reference='R6'", String.class))
                    .isEqualTo("north");
        }

        @Test
        void shouldReportEmptySectionsGivenNoBoxReservationsOnSaturday() throws Exception {
            // given: Saturday has two occupied floor seats and an empty box
            var show = "sat";

            // when: staff inspect remaining space
            var report = mvc.perform(get("/ops/attendance/{show}", show));

            // then: both sections contribute to the report
            report.andExpect(status().isOk()).andExpect(jsonPath("$.sections[0].free").value(6))
                    .andExpect(jsonPath("$.sections[1].free").value(12));
        }

        @Test
        void shouldPersistTheMenuPriceGivenAnOrderForTwoTeas() throws Exception {
            // given: R2 is a confirmed reservation
            var path = "/v2/reservations/R2/snacks";

            // when: the party orders two teas
            var order = mvc.perform(post(path).contentType(APPLICATION_JSON)
                    .content("{\"sku\":\"tea\",\"quantity\":2}"));

            // then: the receipt and charged amount agree
            order.andExpect(status().isCreated()).andExpect(jsonPath("$.totalCents").value(500));
            assertThat(db.queryForObject("SELECT total_cents FROM snack_order WHERE reference='R2'", Integer.class))
                    .isEqualTo(500);
        }
    }
}
