package com.fszuberski.claims;

import java.util.UUID;
import org.junit.jupiter.api.Test;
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

    @Test
    void shouldShowAssignedReviewerGivenAnOpenReview() throws Exception {
        // given: an unassigned review
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO reviews(id) VALUES (?)", id);

        // when: Ana takes the case
        mvc.perform(post("/reviews/{id}/claim", id).contentType(APPLICATION_JSON)
                .content("{\"reviewer\":\"Ana\"}")).andExpect(status().isOk());

        // then: the next read shows the assignment
        mvc.perform(get("/reviews/{id}", id)).andExpect(jsonPath("$.reviewer").value("Ana"));
    }
}
