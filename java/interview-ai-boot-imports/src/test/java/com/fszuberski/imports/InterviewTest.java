package com.fszuberski.imports;

import java.util.UUID;
import org.junit.jupiter.api.Tag;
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
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void shouldSeparateBadRowsFromConflictsGivenAMixedBatch() throws Exception {
        // given: an invalid first occurrence followed by a creation, replay and conflict
        var partner = UUID.randomUUID().toString();
        var rows = """
                [{"reference":"a","country":"XX"},{"reference":"a","country":"GB"},
                 {"reference":"a","country":"GB"},{"reference":"a","country":"DE"}]
                """;

        // when: the partner uploads all four rows at once
        var result = mvc.perform(post("/partners/{partner}/imports", partner)
                .contentType(APPLICATION_JSON).content(rows));

        // then: only the first valid country is stored and every input receives a result
        result.andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].status").value("INVALID"))
                .andExpect(jsonPath("$[1].status").value("CREATED"))
                .andExpect(jsonPath("$[2].status").value("DUPLICATE"))
                .andExpect(jsonPath("$[3].status").value("CONFLICT"));
        assertThat(db.queryForList("SELECT country FROM customers WHERE partner = ?", String.class, partner))
                .containsExactly("GB");
    }
}
