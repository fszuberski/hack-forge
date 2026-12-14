package com.fszuberski.invites;

import java.time.Instant;
import java.util.UUID;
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

@SpringBootTest
@AutoConfigureMockMvc
class StarterTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void shouldAssignApplicantGivenUnusedInvitation() throws Exception {
        // given: an unused invitation valid for another hour
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO invitations(id, expires_at) VALUES (?, ?)", id, Instant.now().plusSeconds(3600).getEpochSecond());

        // when: the invited applicant redeems it
        var receipt = mvc.perform(post("/invitations/{id}/redeem", id).contentType(APPLICATION_JSON)
                .content("{\"applicant\":\"A\"}"));

        // then: receipt and owner agree
        receipt.andExpect(status().isOk()).andExpect(jsonPath("$.applicant").value("A"));
        assertThat(db.queryForObject("SELECT redeemed_by FROM invitations WHERE id = ?", String.class, id))
                .isEqualTo("A");
    }
}
