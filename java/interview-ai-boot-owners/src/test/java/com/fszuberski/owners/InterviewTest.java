package com.fszuberski.owners;

import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 4001})
    void shouldKeepOldStatementGivenInvalidSecondShare(int share) throws Exception {
        // given: the last valid statement contains one owner
        var company = UUID.randomUUID().toString();
        db.update("INSERT INTO companies VALUES (?)", company);
        db.update("INSERT INTO owners VALUES (?, 'Old', 10000)", company);

        // when: the second share is non-positive or brings the total above 100 percent
        var result = mvc.perform(put("/companies/{id}/owners", company).contentType(APPLICATION_JSON)
                .content("[{\"person\":\"A\",\"basisPoints\":6000},{\"person\":\"B\",\"basisPoints\":" + share + "}]"));

        // then: the prior statement survives intact
        result.andExpect(status().isBadRequest());
        mvc.perform(get("/companies/{id}/owners", company)).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].person").value("Old"));
    }
}
