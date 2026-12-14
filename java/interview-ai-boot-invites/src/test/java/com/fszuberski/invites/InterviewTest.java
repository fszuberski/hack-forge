package com.fszuberski.invites;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @TestBean
    Clock clock;

    static Clock clock() {
        return Clock.fixed(Instant.ofEpochSecond(100), ZoneOffset.UTC);
    }

    @ParameterizedTest
    @ValueSource(longs = {99, 100})
    void shouldLeaveInvitationUnusedGivenElapsedDeadline(long deadline) throws Exception {
        // given: an unused invitation that expires before or exactly at second 100
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO invitations(id, expires_at) VALUES (?, ?)", id, deadline);

        // when: the applicant tries at second 100
        var result = mvc.perform(post("/invitations/{id}/redeem", id).contentType(APPLICATION_JSON)
                .content("{\"applicant\":\"A\"}"));

        // then: the expired invitation has no owner
        result.andExpect(status().isGone());
        assertThat(db.queryForObject("SELECT redeemed_by FROM invitations WHERE id = ?", String.class, id)).isNull();
    }
}
