package com.fszuberski.claims;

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
    @CsvSource({"Ben,false", "Ana,true"})
    void shouldKeepOwnerGivenAnIneligibleClaim(String claimant, boolean closed) throws Exception {
        // given: a review assigned to Ana
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO reviews VALUES (?, 'Ana', ?)", id, closed);

        // when: a colleague tries to take over or Ana reclaims a closed case
        var response = mvc.perform(post("/reviews/{id}/claim", id).contentType(APPLICATION_JSON)
                .content("{\"reviewer\":\"" + claimant + "\"}"));

        // then: a conflict preserves the original owner
        response.andExpect(status().isConflict());
        mvc.perform(get("/reviews/{id}", id)).andExpect(jsonPath("$.reviewer").value("Ana"));
    }
}
