package com.fszuberski.checklist;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StarterTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void shouldReportOnlyAddressMissingGivenValidIdentityEvidence() throws Exception {
        // given: a single unexpired identity document
        var id = UUID.randomUUID().toString();
        db.update("INSERT INTO evidence(applicant, kind, expires_on) VALUES (?, 'ID', '2027-01-01')", id);

        // when: the applicant asks for the December checklist
        var report = mvc.perform(get("/applicants/{id}/checklist", id).param("on", "2026-12-01"));

        // then: only proof of address is outstanding
        report.andExpect(status().isOk()).andExpect(jsonPath("$.complete").value(false))
                .andExpect(jsonPath("$.missing", contains("ADDRESS")));
    }
}
