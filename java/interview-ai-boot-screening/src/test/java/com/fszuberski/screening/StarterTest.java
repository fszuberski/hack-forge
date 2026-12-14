package com.fszuberski.screening;

import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

    @ParameterizedTest
    @CsvSource({"ok,CLEAR", "flag,REVIEW"})
    void shouldPersistDecisionGivenAnIdentityResult(String identity, String outcome) throws Exception {
        // given: an applicant with a clear registry reference
        var id = UUID.randomUUID().toString();
        var request = "{\"identityRef\":\"" + identity + "\",\"registryRef\":\"ok\"}";

        // when: the applicant is screened
        var response = mvc.perform(post("/applicants/{id}/screen", id).contentType(APPLICATION_JSON).content(request));

        // then: the response matches the persisted outcome
        response.andExpect(status().isOk()).andExpect(jsonPath("$.outcome").value(outcome));
        assertThat(db.queryForObject("SELECT outcome FROM screenings WHERE applicant = ?", String.class, id))
                .isEqualTo(outcome);
    }
}
