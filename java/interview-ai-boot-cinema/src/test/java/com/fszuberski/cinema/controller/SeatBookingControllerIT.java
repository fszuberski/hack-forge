package com.fszuberski.cinema.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fszuberski.cinema.controller.dto.Confirmation;
import com.fszuberski.cinema.controller.dto.CreateRequest;
import com.fszuberski.cinema.repository.SeatAlreadyBookedException;
import com.fszuberski.cinema.repository.SeatBookingRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    @Autowired
    JdbcTemplate db;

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
                "'   ', noon, 11, 8",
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
            var body = json.createObjectNode()
                    .put("name", name)
                    .put("showCode", showCode)
                    .put("seatRow", String.valueOf(row));

            if ("null".equals(seat)) {
                body.putNull("seatNumber");
            } else if (!"omitted".equals(seat)) {
                body.put("seatNumber", seat);
            }

            // when: the customer attempts to book
            var result = mvc.perform(post("/v1/bookings")
                    .contentType(APPLICATION_JSON)
                    .content(body.toString()));

            // then: the generic error is returned and no booking occupies this row
            var response = result.andExpect(status()
                            .isBadRequest())
                    .andReturn()
                    .getResponse();
            assertThat(json.readTree(response.getContentAsString()))
                    .isEqualTo(json.createObjectNode()
                            .put("message", "Invalid booking"));
            assertThat(repository.findAll())
                    .noneMatch(booking -> booking.getSeatRow() == row);
        }
    }

    @Nested
    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    class SeatAllocation {
        private Confirmation original;

        @BeforeAll
        void reserveNoonSeat() throws Exception {
            original = created(book("Ada", "noon", "3", "8"));
        }

        @Test
        void shouldPersistBookingGivenAvailableSpace() throws Exception {
            // given: a valid request for a free allocation at the matinee
            // when: the customer receives a public reference
            var confirmation = created(book("Ada", "matinee", "3", "8"));

            // then: a new repository read sees the committed row and database timestamp
            assertThat(confirmation.name())
                    .isEqualTo("Ada");
            var saved = repository.findByReference(confirmation.reference())
                    .orElseThrow();
            assertThat(saved.getName())
                    .isEqualTo("Ada");
            assertThat(saved.getCreatedAt())
                    .isNotNull();
        }

        @ParameterizedTest
        @CsvSource({"noon,4,8", "noon,3,9", "evening,3,8"})
        void shouldKeepBothBookingsGivenDifferentAllocation(String show, String row, String seat) throws Exception {
            // given: Ada holds noon/3/8 and Bo changes one allocation coordinate
            // when: Bo reserves the other allocation
            var second = created(book("Bo", show, row, seat));

            // then: both customers have separate committed bookings
            assertThat(second)
                    .isEqualTo(new Confirmation(second.reference(), "Bo", show, row, seat));
            assertThat(db.queryForObject("SELECT COUNT(*) FROM seat_booking WHERE reference IN (?, ?)",
                    Integer.class, original.reference(), second.reference()))
                    .isEqualTo(2);
        }

        @ParameterizedTest
        @CsvSource({"Bo,noon,3,8", "Ada,noon,3,8", "Bo,noon,03,08", "Bo,' noon ',3,8"})
        void shouldPreserveOriginalGivenConflict(String name, String show, String row, String seat) throws Exception {
            // given: Ada already holds the canonical noon/3/8 allocation
            // when: another request targets that allocation
            var result = book(name, show, row, seat);

            // then: the translated conflict preserves the cause and the sole original booking
            var conflict = result.andExpect(status()
                            .isConflict())
                    .andExpect(jsonPath("$.message")
                            .value("Seat already booked"))
                    .andReturn()
                    .getResolvedException();
            assertThat(conflict)
                    .isInstanceOf(SeatAlreadyBookedException.class)
                    .hasCauseInstanceOf(DataIntegrityViolationException.class);
            assertThat(original)
                    .isEqualTo(new Confirmation(original.reference(), "Ada", "noon", "3", "8"));
            assertThat(find(original.reference()))
                    .isEqualTo(original);
            var bookings = db.query("""
                    SELECT reference, name, show_code, seat_row, seat_number FROM seat_booking
                    WHERE show_code_slug = 'noon' AND seat_row = 3 AND seat_number = 8
                    """, (rs, index) -> new Confirmation(rs.getString(1), rs.getString(2),
                    rs.getString(3), rs.getString(4), rs.getString(5)));
            assertThat(bookings)
                    .containsExactly(original);
        }
    }

    @Nested
    class HistoricalBookings {
        @Test
        void shouldUseCanonicalCodeGivenHistoricalBooking() throws Exception {
            // given: an upgraded booking with the customer's original show text
            db.update("""
                    INSERT INTO seat_booking(reference, name, show_code, show_code_slug, seat_row, seat_number)
                    VALUES ('historical', 'Ada', 'Matinée', 'matinee', 12, 8)
                    """);

            // when: a customer requests the same canonical allocation
            var result = book("Bo", "matinee", "12", "8");

            // then: the original confirmation uses the slug without losing the source text
            result.andExpect(status()
                    .isConflict());
            assertThat(find("historical"))
                    .isEqualTo(new Confirmation("historical", "Ada", "matinee", "12", "8"));
            assertThat(db.queryForObject("SELECT show_code FROM seat_booking WHERE reference='historical'", String.class))
                    .isEqualTo("Matinée");
        }
    }

    @Nested
    class ErrorHandling {
        @Test
        void shouldRejectBookingGivenNoncanonicalShow() throws Exception {
            // given: a free seat with an uppercase show code
            // when: the customer submits the invalid slug
            var result = book("Bo", "NOON", "12", "10");

            // then: the response identifies invalid input
            result.andExpect(status()
                            .isBadRequest())
                    .andExpect(jsonPath("$.message")
                            .value("Invalid booking"));
        }

        @Test
        void shouldReturnServerErrorGivenUnrelatedDuplicate() throws Exception {
            // given: a test-only unique index limits one screening to a single booking
            db.execute("""
                    CREATE UNIQUE INDEX uq_special ON seat_booking ((IF(show_code = 'special', 1, NULL)))
                    """);
            try {
                created(book("Ada", "special", "12", "9"));

                // when: the seat is available but the screening limit is reached
                var result = book("Bo", "special", "12", "11");

                // then: no allocation conflict or database details are reported
                result.andExpect(status()
                                .isInternalServerError())
                        .andExpect(jsonPath("$.message")
                                .value("Internal server error"));
            } finally {
                db.execute("DROP INDEX uq_special ON seat_booking");
            }
        }
    }

    private ResultActions book(String name, String show, String row, String seat) throws Exception {
        return mvc.perform(post("/v1/bookings")
                .contentType(APPLICATION_JSON)
                .content(json.writeValueAsBytes(new CreateRequest(name, show, row, seat))));
    }

    private Confirmation created(ResultActions result) throws Exception {
        var response = result.andExpect(status()
                        .isCreated())
                .andReturn()
                .getResponse();
        return json.readValue(response.getContentAsByteArray(), Confirmation.class);
    }

    private Confirmation find(String reference) throws Exception {
        var response = mvc.perform(get("/v1/bookings/{reference}", reference))
                .andExpect(status()
                        .isOk())
                .andReturn()
                .getResponse();
        return json.readValue(response.getContentAsByteArray(), Confirmation.class);
    }
}
