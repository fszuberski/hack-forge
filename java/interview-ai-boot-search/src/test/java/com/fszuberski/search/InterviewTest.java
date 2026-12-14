package com.fszuberski.search;

import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void shouldContinueInsideATieGivenThePreviousRow() throws Exception {
        // given: three submissions share an epoch second and one has already been read
        var partner = UUID.randomUUID().toString();
        db.update("INSERT INTO applications VALUES (?, 1, 10, 'CLEAR'), (?, 2, 10, 'CLEAR'), (?, 3, 10, 'CLEAR')",
                partner, partner, partner);

        // when: the caller resumes after ID 3
        var page = mvc.perform(get("/partners/{partner}/cases", partner)
                .param("after", "10:3").param("limit", "1"));

        // then: the middle row is followed by a cursor to the last row
        page.andExpect(status().isOk()).andExpect(jsonPath("$.items[0].id").value(2))
                .andExpect(jsonPath("$.next").value("10:2"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 101})
    void shouldRejectInvalidPageSizeGivenAnEmptyPartner(int limit) throws Exception {
        // given: a partner with no cases and an invalid limit
        var partner = UUID.randomUUID().toString();

        // when: the list endpoint receives the invalid size
        var page = mvc.perform(get("/partners/{partner}/cases", partner).param("limit", String.valueOf(limit)));

        // then: validation is independent of available data
        page.andExpect(status().isBadRequest());
    }
}
