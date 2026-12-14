package com.fszuberski.courts.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fszuberski.courts.repository.CourtReservationRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CourtReservationControllerIT {
    @Autowired MockMvc mvc;
    @Autowired CourtReservationRepository repository;
    @Autowired ObjectMapper json;

    @Test
    void shouldPersistBookingGivenAvailableSpace() throws Exception {
        // given: a valid request for a free allocation
        var body = """
                {"name":"Ada","court":"clay","playDate":"2027-06-01","startMinute":"540","endMinute":"600"}
                """;

        // when: the customer receives a public reference
        var result = mvc.perform(post("/v1/reservations").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Ada"))
                .andReturn();

        // then: a new repository read sees the committed row and database timestamp
        var reference = json.readTree(result.getResponse().getContentAsString()).required("reference").asText();
        var saved = repository.findByReference(reference).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Ada");
        assertThat(saved.getCreatedAt()).isNotNull();
    }
}
