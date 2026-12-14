package com.fszuberski.imports;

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
    void shouldCreateBothCustomersGivenDistinctReferences() throws Exception {
        // given: a fresh partner uploading two different customers
        var partner = UUID.randomUUID().toString();
        var rows = """
                [{"reference":"a","country":"GB"},{"reference":"b","country":"DE"}]
                """;

        // when: the partner uploads the batch
        var result = mvc.perform(post("/partners/{partner}/imports", partner)
                .contentType(APPLICATION_JSON).content(rows));

        // then: the response preserves row order and both customers exist
        result.andExpect(status().isOk()).andExpect(jsonPath("$[0].status").value("CREATED"))
                .andExpect(jsonPath("$[1].index").value(1)).andExpect(jsonPath("$[1].status").value("CREATED"));
        assertThat(db.queryForObject("SELECT count(*) FROM customers WHERE partner = ?", Integer.class, partner))
                .isEqualTo(2);
    }
}
