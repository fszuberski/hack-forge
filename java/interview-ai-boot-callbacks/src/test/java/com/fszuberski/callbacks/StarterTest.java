package com.fszuberski.callbacks;

import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
class StarterTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @ParameterizedTest
    @ValueSource(strings = {"CLEAR", "REFER"})
    void shouldExposeVerdictGivenFirstCallback(String verdict) throws Exception {
        // given: a pending case
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO cases(id) VALUES (?)", id);

        // when: the provider sends a verdict
        mvc.perform(post("/cases/{id}/callbacks", id).contentType(APPLICATION_JSON)
                .content("{\"revision\":3,\"verdict\":\"" + verdict + "\"}")).andExpect(status().isOk());

        // then: a subsequent lookup sees the new revision and verdict
        mvc.perform(get("/cases/{id}", id)).andExpect(jsonPath("$.revision").value(3))
                .andExpect(jsonPath("$.verdict").value(verdict));
    }
}
