package com.fszuberski.search;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StarterTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void shouldListOnlyPartnerCasesGivenSharedIds() throws Exception {
        // given: two partners use the same local ID
        var partner = UUID.randomUUID().toString();
        db.update("INSERT INTO applications VALUES (?, 1, 10, 'CLEAR'), (?, 1, 12, 'PENDING')",
                partner, partner + "-other");

        // when: the first partner lists cases
        var page = mvc.perform(get("/partners/{partner}/cases", partner));

        // then: only its own row is visible
        page.andExpect(status().isOk()).andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].state").value("CLEAR"));
    }
}
