package com.fszuberski.workshops;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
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

    @Test
    void shouldRejectTheWholePartyGivenOnlyOneSeatRemaining() throws Exception {
        // given: a four-seat workshop has one member occupying three places
        var body = "{\"name\":\"Jo\",\"workshop\":\"pottery\",\"memberCode\":\"m1\",\"seats\":\"3\"}";
        mvc.perform(post("/v1/enrolments").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        // when: another member requests two seats
        var result = mvc.perform(post("/v1/enrolments").contentType(APPLICATION_JSON)
                .content(body.replace("m1", "m2").replace("3", "2")));

        // then: the second group receives no seats
        result.andExpect(status().isConflict());
        assertThat(db.queryForObject("SELECT sum(seats) FROM enrolment WHERE workshop='pottery'", Integer.class))
                .isEqualTo(3);
    }

    @Test
    void shouldReportFullCapacityGivenAnEmptyWorkshop() throws Exception {
        // given: the printmaking workshop has six places and no enrolments
        var workshop = "printmaking";

        // when: the desk checks availability
        var result = mvc.perform(get("/v1/workshops/{code}/availability", workshop));

        // then: all six places remain
        result.andExpect(status().isOk()).andExpect(jsonPath("$.remaining").value(6));
    }
}
