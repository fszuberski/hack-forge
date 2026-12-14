package com.fszuberski.intake;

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
    void shouldReturnStoredApplicationGivenANewPartnerReference() throws Exception {
        // given: a partner with a new application
        var partner = UUID.randomUUID().toString();
        var url = "/partners/" + partner + "/applications";

        // when: the partner submits its first application
        mvc.perform(post(url).contentType(APPLICATION_JSON)
                        .content("{\"reference\":\"r1\",\"name\":\"Acme\"}"))
                .andExpect(status().isCreated());

        // then: only that partner can retrieve the committed record
        var id = db.queryForObject("SELECT id FROM applications WHERE partner = ?", Long.class, partner);
        mvc.perform(get(url + "/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Acme"));
        mvc.perform(get("/partners/other/applications/" + id)).andExpect(status().isNotFound());
    }
}
