package com.fszuberski.cinema;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("interview")
@SpringBootTest
@AutoConfigureMockMvc
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void shouldAcceptSameSeatGivenDifferentScreenings() throws Exception {
        // given: seat 1 in row 2 is occupied at noon
        var noon = "{\"name\":\"Ada\",\"showCode\":\"noon\",\"seatRow\":\"2\",\"seatNumber\":\"1\"}";
        mvc.perform(post("/v1/bookings").contentType(APPLICATION_JSON).content(noon))
                .andExpect(status().isCreated());

        // when: another screening sells the same seat
        var sale = mvc.perform(post("/v1/bookings").contentType(APPLICATION_JSON)
                .content(noon.replace("noon", "evening")));

        // then: both screenings have independent reservations
        sale.andExpect(status().isCreated());
        assertThat(db.queryForObject("SELECT count(*) FROM seat_booking WHERE seat_row=2 AND seat_number=1",
                Integer.class)).isEqualTo(2);
    }

    @Test
    void shouldReturnConflictGivenAnOccupiedSeat() throws Exception {
        // given: another customer holds the requested seat
        var body = "{\"name\":\"Ada\",\"showCode\":\"late\",\"seatRow\":\"7\",\"seatNumber\":\"2\"}";
        mvc.perform(post("/v1/bookings").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        // when: a second customer requests it
        var result = mvc.perform(post("/v1/bookings").contentType(APPLICATION_JSON)
                .content(body.replace("Ada", "Bo")));

        // then: report the specific conflict
        result.andExpect(status().isConflict()).andExpect(jsonPath("$.message").value("Seat already booked"));
    }
}
