package com.fszuberski.callbacks;

import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @ParameterizedTest
    @CsvSource({"6,200", "8,409"})
    void shouldKeepClearGivenAnOlderOrConflictingVerdict(int revision, int code) throws Exception {
        // given: operations already received revision eight
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO cases VALUES (?, 8, 'CLEAR')", id);

        // when: an earlier or conflicting callback arrives
        var result = mvc.perform(post("/cases/{id}/callbacks", id).contentType(APPLICATION_JSON)
                .content("{\"revision\":" + revision + ",\"verdict\":\"REFER\"}"));

        // then: the response distinguishes a conflict and the original decision survives
        result.andExpect(status().is(code));
        mvc.perform(get("/cases/{id}", id)).andExpect(jsonPath("$.revision").value(8))
                .andExpect(jsonPath("$.verdict").value("CLEAR"));
    }
}
