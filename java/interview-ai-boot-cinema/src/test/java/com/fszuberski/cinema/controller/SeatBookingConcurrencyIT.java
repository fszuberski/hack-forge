package com.fszuberski.cinema.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fszuberski.cinema.controller.dto.Confirmation;
import com.fszuberski.cinema.controller.dto.CreateRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.function.IntFunction;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:tc:mysql:8.4:///concurrency?TC_DAEMON=true")
@AutoConfigureMockMvc
class SeatBookingConcurrencyIT {
    private static final int CUSTOMERS = 10;
    private final String suffix = "-" + UUID.randomUUID();

    @Autowired
    MockMvc mvc;
    @Autowired
    ObjectMapper json;
    @Autowired
    JdbcTemplate db;

    @RepeatedTest(5)
    void shouldSellOnlyOnceGivenIdenticalSeatRequests() throws Exception {
        // given: row 3 seat 8 is free at noon
        var noon = "noon" + suffix;

        // when: ten customers request the same seat together
        var outcomes = race(i -> request(i, noon, "3", "8"));

        // then: one booking survives and nine customers receive conflicts
        verifyBookings(outcomes, 1);
    }

    @RepeatedTest(5)
    void shouldSellOnlyOnceGivenEquivalentCoordinates() throws Exception {
        // given: one free noon seat with two equivalent coordinate spellings
        var noon = "noon" + suffix;

        // when: five customers use each spelling concurrently
        var outcomes = race(i -> i <= 5 ? request(i, noon, "3", "8") : request(i, noon, "03", "08"));

        // then: only one customer gets the normalized seat
        verifyBookings(outcomes, 1);
    }

    @RepeatedTest(5)
    void shouldConfirmEveryBookingGivenDifferentScreenings() throws Exception {
        // given: row 3 seat 8 is free at ten different screenings
        // when: one customer books each screening at the same time
        var outcomes = race(i -> request(i, "show-" + i + suffix, "3", "8"));

        // then: each screening has its own confirmed booking
        verifyBookings(outcomes, 10);
    }

    @RepeatedTest(5)
    void shouldConfirmEveryBookingGivenDifferentSeats() throws Exception {
        // given: seats 1 through 10 are free in row 3 at noon
        var noon = "noon" + suffix;

        // when: ten customers each request a different seat concurrently
        var outcomes = race(i -> request(i, noon, "3", String.valueOf(i)));

        // then: all ten seats are independently confirmed
        verifyBookings(outcomes, 10);
    }

    @RepeatedTest(5)
    void shouldSellOncePerScreeningGivenTwoGroupsOfCompetitors() throws Exception {
        // given: the same seat is free at noon and in the evening
        var noon = "noon" + suffix;
        var evening = "evening" + suffix;

        // when: five customers compete for each screening simultaneously
        var outcomes = race(i -> request(i, i <= 5 ? noon : evening, "3", "8"));

        // then: each group has one winner and four conflicts
        verifyBookings(outcomes, 2);
    }

    private CreateRequest request(int customer, String screening, String row, String seat) {
        return new CreateRequest("Customer " + customer, screening, row, seat);
    }

    private List<OutcomeData> race(IntFunction<CreateRequest> requests) throws Exception {
        var ready = new CyclicBarrier(CUSTOMERS);
        var tasks = new ArrayList<Callable<OutcomeData>>();
        for (int i = 1; i <= CUSTOMERS; i++) {
            var request = requests.apply(i);
            var booking = post("/v1/bookings")
                    .contentType(APPLICATION_JSON)
                    .content(json.writeValueAsBytes(request));
            tasks.add(() -> {
                ready.await(10, SECONDS);
                var response = mvc.perform(booking)
                        .andReturn()
                        .getResponse();
                return new OutcomeData(request, response.getStatus(), json.readTree(response.getContentAsByteArray()));
            });
        }

        // TODO-AGENT: use virtual threads instead
        var workers = Executors.newFixedThreadPool(CUSTOMERS);
        try {
            var outcomes = new ArrayList<OutcomeData>();
            for (var result : workers.invokeAll(tasks, 30, SECONDS)) {
                outcomes.add(result.get());
            }
            return outcomes;
        } finally {
            workers.shutdownNow();
            assertThat(workers.awaitTermination(10, SECONDS))
                    .as("booking workers terminated")
                    .isTrue();
        }
    }

    private void verifyBookings(List<OutcomeData> outcomes, int expectedWinners) throws Exception {
        var requested = new HashSet<AllocationData>();
        var confirmed = new ArrayList<AllocationData>();
        var winners = new ArrayList<Confirmation>();
        for (var outcome : outcomes) {
            var request = outcome.request();
            var allocation = new AllocationData(request.showCode(), Integer.parseInt(request.seatRow()),
                    Integer.parseInt(request.seatNumber()));
            requested.add(allocation);
            if (outcome.status() == 409) {
                assertThat(outcome.body())
                        .isEqualTo(json.createObjectNode()
                                .put("message", "Seat already booked"));
                continue;
            }

            assertThat(outcome.status())
                    .as("POST %s: %s", request, outcome.body())
                    .isEqualTo(201);
            var reference = outcome.body()
                    .required("reference")
                    .textValue();
            assertThat(reference)
                    .isNotBlank();
            var winner = new Confirmation(reference, request.name(), allocation.show(),
                    String.valueOf(allocation.row()), String.valueOf(allocation.seat()));
            JsonNode expected = json.valueToTree(winner);
            assertThat(outcome.body())
                    .isEqualTo(expected);
            var lookup = mvc.perform(get("/v1/bookings/{reference}", reference))
                    .andExpect(status()
                            .isOk())
                    .andReturn()
                    .getResponse();
            assertThat(json.readTree(lookup.getContentAsByteArray()))
                    .isEqualTo(outcome.body());
            confirmed.add(allocation);
            winners.add(winner);
        }

        assertThat(confirmed)
                .hasSize(expectedWinners)
                .containsExactlyInAnyOrderElementsOf(requested);
        var committed = db.query("""
                SELECT reference, name, show_code_slug, seat_row, seat_number
                FROM seat_booking WHERE show_code_slug LIKE ?
                """, (rs, index) -> new Confirmation(rs.getString(1), rs.getString(2),
                rs.getString(3), rs.getString(4), rs.getString(5)), "%" + suffix);
        assertThat(committed)
                .containsExactlyInAnyOrderElementsOf(winners);
    }

    private record OutcomeData(CreateRequest request, int status, JsonNode body) {}

    private record AllocationData(String show, int row, int seat) {}
}
