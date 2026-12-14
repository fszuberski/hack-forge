package com.fszuberski.outbox;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StarterTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void shouldPersistApprovalGivenAnExistingApplication() throws Exception {
        // given: a pending application
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO applications(id) VALUES (?)", id);

        // when: the operator approves it
        var result = mvc.perform(post("/applications/{id}/approve", id));

        // then: the change is committed before the response is observed
        result.andExpect(status().isNoContent());
        assertThat(db.queryForObject("SELECT approved FROM applications WHERE id = ?", Boolean.class, id)).isTrue();
    }
}
