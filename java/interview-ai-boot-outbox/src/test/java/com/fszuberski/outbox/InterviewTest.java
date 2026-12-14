package com.fszuberski.outbox;

import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @ParameterizedTest
    @ValueSource(ints = {1, 2})
    void shouldQueueOnePendingEventGivenApprovalAttempts(int attempts) throws Exception {
        // given: a pending application with no prior notifications
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO applications(id) VALUES (?)", id);

        // when: an operator approves and may retry before delivery
        for (int i = 0; i < attempts; i++) {
            mvc.perform(post("/applications/{id}/approve", id)).andExpect(status().isNoContent());
        }

        // then: the dispatcher has exactly one unsent notification
        assertThat(db.queryForList("SELECT sent FROM outbox WHERE application_id = ?", Boolean.class, id))
                .containsExactly(false);
    }
}
