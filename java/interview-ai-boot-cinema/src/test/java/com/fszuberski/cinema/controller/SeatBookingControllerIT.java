package com.fszuberski.cinema.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fszuberski.cinema.repository.SeatBookingRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SeatBookingControllerIT {
    @Autowired
    MockMvc mvc;
    @Autowired
    SeatBookingRepository repository;
    @Autowired
    ObjectMapper json;

    @Nested
    class BookingValidation {

        @ParameterizedTest
        @CsvSource({
                "Ada, noon, 1, 8, 1",
                "' Ada ', ' noon ', ' 02 ', ' 08 ', 2"
        })
        void shouldConfirmAndPersistNormalizedBookingGivenPlainOrPaddedFields(
                String name, String showCode, String row, String seat, int expectedRow) throws Exception {
            // given: plain or padded booking details for a free seat
            var body = json.createObjectNode()
                    .put("name", name)
                    .put("showCode", showCode)
                    .put("seatRow", row)
                    .put("seatNumber", seat);

            // when: the customer submits the booking
            var result = mvc.perform(post("/v1/bookings")
                    .contentType(APPLICATION_JSON)
                    .content(body.toString()));

            // then: the confirmation and the committed booking agree on normalized values
            var response = result.andExpect(status()
                    .isCreated())
                    .andExpect(jsonPath("$.name")
                            .value("Ada"))
                    .andExpect(jsonPath("$.showCode")
                            .value("noon"))
                    .andExpect(jsonPath("$.seatRow")
                            .value(String.valueOf(expectedRow)))
                    .andExpect(jsonPath("$.seatNumber")
                            .value("8"))
                    .andReturn()
                    .getResponse();

            var reference = json.readTree(response.getContentAsString())
                    .required("reference")
                    .asText();

            assertThat(reference)
                    .isNotBlank();
            var saved = repository.findByReference(reference)
                    .orElseThrow();
            assertThat(saved.getName())
                    .isEqualTo("Ada");
            assertThat(saved.getShowCode())
                    .isEqualTo("noon");
            assertThat(saved.getSeatRow())
                    .isEqualTo(expectedRow);
            assertThat(saved.getSeatNumber())
                    .isEqualTo(8);
        }

        @ParameterizedTest
        @CsvSource({
                "'   ', noon, 4, 8",
                "Ada, '   ', 5, 8",
                "Ada, noon, 13, 8",
                "Ada, noon, 6, 21",
                "Ada, noon, 7, +8",
                "Ada, noon, 8, 2147483648",
                "Ada, noon, 9, null",
                "Ada, noon, 10, omitted"
        })
        void shouldRejectWithoutSavingGivenInvalidDetails(String name, String showCode, int row, String seat)
                throws Exception {
            // given: one invalid field in a request for an otherwise unused row
            var body = json.createObjectNode().put("name", name)
                    .put("showCode", showCode).put("seatRow", String.valueOf(row));

            if ("null".equals(seat)) {
                body.putNull("seatNumber");
            } else if (!"omitted".equals(seat)) {
                body.put("seatNumber", seat);
            }

            // when: the customer attempts to book
            var result = mvc.perform(post("/v1/bookings").contentType(APPLICATION_JSON).content(body.toString()));

            // then: the generic error is returned and no booking occupies this row
            var response = result
                    .andExpect(status().isBadRequest())
                    .andReturn()
                    .getResponse();
            assertThat(json.readTree(response.getContentAsString()))
                    .isEqualTo(json.createObjectNode().put("message", "Invalid booking"));
            assertThat(repository.findAll()).noneMatch(booking -> booking.getSeatRow() == row);
        }
    }

    @Test
    void shouldPersistBookingGivenAvailableSpace() throws Exception {
        // given: a valid request for a free allocation
        var body = """
                {"name":"Ada","showCode":"matinee","seatRow":"3","seatNumber":"8"}
                """;

        // when: the customer receives a public reference
        var result = mvc.perform(post("/v1/bookings").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Ada"))
                .andReturn();

        // then: a new repository read sees the committed row and database timestamp
        var reference = json.readTree(result.getResponse().getContentAsString()).required("reference").asText();
        var saved = repository.findByReference(reference).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Ada");
        assertThat(saved.getCreatedAt()).isNotNull();
    }
}
