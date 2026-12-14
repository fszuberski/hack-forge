package com.fszuberski.courts;

import java.time.LocalDate;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Tag("interview")
@SpringBootTest
@AutoConfigureMockMvc
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @ParameterizedTest
    @CsvSource({"2027-07-01,510,570", "2027-07-02,510,660", "2027-07-03,570,600"})
    void shouldPreventDoubleBookingGivenOverlappingTimes(String date, String start, String end) throws Exception {
        // given: the grass court is reserved from 09:00 to 10:30
        var body = """
                {"name":"Ada","court":"grass","playDate":"%s","startMinute":"%s","endMinute":"%s"}
                """;
        mvc.perform(post("/v1/reservations").contentType(APPLICATION_JSON)
                .content(body.formatted(date, "540", "630"))).andExpect(status().isCreated());

        // when: another reservation intersects the occupied window
        var result = mvc.perform(post("/v1/reservations").contentType(APPLICATION_JSON)
                .content(body.formatted(date, start, end)));

        // then: the second request conflicts without leaving another row
        result.andExpect(status().isConflict());
        assertThat(db.queryForObject("SELECT count(*) FROM court_reservation WHERE court = 'grass' AND play_date = ?",
                Integer.class, LocalDate.parse(date))).isEqualTo(1);
    }
}
