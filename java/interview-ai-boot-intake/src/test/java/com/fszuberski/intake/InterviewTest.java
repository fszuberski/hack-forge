package com.fszuberski.intake;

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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @ParameterizedTest
    @CsvSource({"Acme,200", "Changed,409"})
    void shouldPreserveTheOriginalGivenARepeatedReference(String name, int expected) throws Exception {
        // given: the first request committed but the client lost the response
        var partner = UUID.randomUUID().toString();
        var url = "/partners/" + partner + "/applications";
        mvc.perform(post(url).contentType(APPLICATION_JSON)
                .content("{\"reference\":\"r1\",\"name\":\"Acme\"}")).andExpect(status().isCreated());

        // when: the partner resends the reference with the same or a different name
        var retry = mvc.perform(post(url).contentType(APPLICATION_JSON)
                .content("{\"reference\":\"r1\",\"name\":\"" + name + "\"}"));

        // then: the response distinguishes replay from conflict and only Acme exists
        retry.andExpect(status().is(expected));
        assertThat(db.queryForList("SELECT name FROM applications WHERE partner = ?", String.class, partner))
                .containsExactly("Acme");
    }
}
