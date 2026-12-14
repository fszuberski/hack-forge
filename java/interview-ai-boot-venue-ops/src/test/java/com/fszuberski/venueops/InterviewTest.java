package com.fszuberski.venueops;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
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

@Tag("interview")
@SpringBootTest
@AutoConfigureMockMvc
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Nested
    class Move {
        @Test
        void shouldKeepOriginalSeatsGivenAConflictAfterOneSuccessfulInsert() throws Exception {
            // given: R1 has floor seats 3–5; another party owns box seat six
            var url = "/v2/reservations/R1/move";

            // when: the desk requests box seats five through seven
            mvc.perform(post(url).contentType(APPLICATION_JSON)
                    .content("{\"section\":\"box\",\"firstSeat\":5}")).andExpect(status().isConflict());

            // then: the conflict does not release or partially move the original group
            assertThat(db.queryForList("""
                    SELECT concat(section_code, ':', seat_number) FROM seat_assignment
                    WHERE reference = 'R1' ORDER BY seat_number
                    """, String.class)).containsExactly("floor:3", "floor:4", "floor:5");
        }

        @ParameterizedTest
        @CsvSource({"R4,14", "R6,15"})
        void shouldRejectMoveGivenCancelledOrAdmittedParty(String reference, int target) throws Exception {
            // given: a cancelled reservation or a group already inside the venue
            var path = "/v2/reservations/" + reference + "/move";

            // when: the operator requests an otherwise available floor seat
            var move = mvc.perform(post(path).contentType(APPLICATION_JSON)
                    .content("{\"section\":\"floor\",\"firstSeat\":" + target + "}"));

            // then: neither kind of ticket can move
            move.andExpect(status().isConflict());
        }

        @Test
        void shouldRejectAnOverrunGivenOnlyOneRemainingPosition() throws Exception {
            // given: R3 is a two-person party for Saturday's fourteen-seat floor
            var path = "/v2/reservations/R3";

            // when: the requested party would extend past the last seat
            var move = mvc.perform(post(path + "/move").contentType(APPLICATION_JSON)
                    .content("{\"section\":\"floor\",\"firstSeat\":14}"));

            // then: the request is invalid and both original seats remain
            move.andExpect(status().isBadRequest());
            mvc.perform(get(path)).andExpect(jsonPath("$.seats[0].seatNumber").value(3))
                    .andExpect(jsonPath("$.seats[1].seatNumber").value(4));
        }
    }
}
