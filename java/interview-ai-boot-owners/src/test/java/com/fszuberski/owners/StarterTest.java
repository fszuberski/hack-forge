package com.fszuberski.owners;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StarterTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void shouldReturnNewOwnersGivenAReplacement() throws Exception {
        // given: an existing company with one owner
        var company = UUID.randomUUID().toString();
        db.update("INSERT INTO companies VALUES (?)", company);
        db.update("INSERT INTO owners VALUES (?, 'Old', 10000)", company);

        // when: a new ownership statement replaces the old one
        mvc.perform(put("/companies/{id}/owners", company).contentType(APPLICATION_JSON)
                .content("[{\"person\":\"New\",\"basisPoints\":6000}]")).andExpect(status().isOk());

        // then: subsequent reads show only the replacement
        mvc.perform(get("/companies/{id}/owners", company)).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].person").value("New"));
    }
}
