package com.fszuberski.checklist;

import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @ParameterizedTest
    @CsvSource({"2026-11-30,false", "2026-12-01,false", "2027-01-01,true"})
    void shouldRequireReplacementGivenUnusableIdentityEvidence(String expiry, boolean revoked) throws Exception {
        // given: identity evidence that is expired or revoked
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO evidence(applicant, kind, expires_on, revoked) VALUES (?, 'ID', ?, ?)",
                id, LocalDate.parse(expiry), revoked);

        // when: the applicant asks for the checklist on December first
        var report = mvc.perform(get("/applicants/{id}/checklist", id).param("on", "2026-12-01"));

        // then: both required kinds are missing
        report.andExpect(jsonPath("$.missing", contains("ADDRESS", "ID")));
    }
}
