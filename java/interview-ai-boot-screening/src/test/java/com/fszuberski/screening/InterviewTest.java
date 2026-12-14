package com.fszuberski.screening;

import java.util.UUID;
import org.junit.jupiter.api.Tag;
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
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @ParameterizedTest
    @CsvSource({"flag,REVIEW", "offline,PENDING"})
    void shouldWithholdClearanceGivenUnresolvedRegistry(String registry, String expected) throws Exception {
        // given: identity passes but the registry does not confirm clearance
        var id = UUID.randomUUID().toString();
        var request = "{\"identityRef\":\"ok\",\"registryRef\":\"" + registry + "\"}";

        // when: the service evaluates both sources
        var response = mvc.perform(post("/applicants/{id}/screen", id).contentType(APPLICATION_JSON).content(request));

        // then: a match and an outage have different non-clear outcomes
        response.andExpect(status().isOk()).andExpect(jsonPath("$.outcome").value(expected));
        assertThat(db.queryForObject("SELECT outcome FROM screenings WHERE applicant = ?", String.class, id))
                .isEqualTo(expected);
    }
}
