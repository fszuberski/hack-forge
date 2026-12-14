package com.fszuberski.cabins;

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
    void shouldReturnConsecutiveConfirmationsGivenRoomAtDeckEnd() throws Exception {
        // given: the final three cabins are available
        var request = """
                {"name":"Bo","sailing":"noon","deck":"2","cabin":"18","count":"3"}
                """;

        // when: one party books the final block
        var result = mvc.perform(post("/v1/cabins/group").contentType(APPLICATION_JSON).content(request));

        // then: confirmations are ordered by cabin number
        result.andExpect(status().isCreated()).andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].cabin").value("18")).andExpect(jsonPath("$[2].cabin").value("20"));
    }

    @Test
    void shouldLeaveOnlyTheOriginalBookingGivenAMiddleCollision() throws Exception {
        // given: another party already reserved cabin eight
        var one = "{\"name\":\"Jo\",\"sailing\":\"dusk\",\"deck\":\"1\",\"cabin\":\"8\"}";
        mvc.perform(post("/v1/cabins").contentType(APPLICATION_JSON).content(one)).andExpect(status().isCreated());

        // when: a group asks for cabins seven through nine
        var result = mvc.perform(post("/v1/cabins/group").contentType(APPLICATION_JSON).content("""
                {"name":"May","sailing":"dusk","deck":"1","cabin":"7","count":"3"}
                """));

        // then: even cabin seven remains free
        result.andExpect(status().isConflict());
        assertThat(db.queryForList("SELECT cabin FROM cabin_booking WHERE sailing='dusk'", Integer.class))
                .containsExactly(8);
    }
}
