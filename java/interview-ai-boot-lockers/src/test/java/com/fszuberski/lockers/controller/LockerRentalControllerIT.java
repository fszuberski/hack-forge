package com.fszuberski.lockers.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fszuberski.lockers.repository.LockerRental;
import com.fszuberski.lockers.repository.LockerRentalRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LockerRentalControllerIT {
    @Autowired
    MockMvc mvc;
    @Autowired
    LockerRentalRepository repository;
    @Autowired
    ObjectMapper json;

    @Test
    void shouldPersistBookingGivenAvailableSpace() throws Exception {
        // given: a valid request for a free allocation
        var body = """
                {"name":"Ada","station":"north","lockerNumber":"4"}
                """;

        // when: the customer receives a public reference
        var result = mvc.perform(post("/v1/rentals").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Ada"))
                .andReturn();

        // then: a new repository read sees the committed row and database timestamp
        var reference = json.readTree(result.getResponse().getContentAsString()).required("reference").asText();
        var saved = repository.findByReference(reference).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Ada");
        assertThat(saved.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldReturnConflictGivenAnOccupiedLocker() throws Exception {
        // given: Ada already rents the requested locker
        var reference = randomReference();
        repository.save(new LockerRental(reference, "Ada", "east", 4));
        var body = """
                {"name":"Sam","station":"east","lockerNumber":"4"}
                """;

        // when: Sam requests the same locker
        var result = mvc.perform(post("/v1/rentals")
                .contentType(APPLICATION_JSON)
                .content(body));

        // then: Sam gets a conflict and Ada's rental remains
        result.andExpect(status().isConflict());
        var saved = repository.findByReference(reference).orElseThrow();
        assertThat(saved.getName()).isEqualTo("Ada");
    }

    @Test
    void shouldReturnBadRequestGivenValidationFails() throws Exception {
        // given: the requested locker is free but the customer name is empty
        var body = """
                {"name":"","station":"north","lockerNumber":"5"}
                """;

        // when/then: creating a rental with an empty name returns bad request
        mvc.perform(post("/v1/rentals")
                        .contentType(APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    private static String randomReference() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    @Nested
    class Collect {
        @Test
        void shouldRemoveReceiptGivenFirstCollection() throws Exception {
            // given: an active rental with a known reference
            var reference = randomReference();
            repository.save(new LockerRental(reference, "Ada", "west", 4));

            // when: the passenger first collects their luggage and receives no content
            mvc.perform(post("/v1/rentals/{reference}/collect", reference))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));

            // then: the desk can no longer look up the receipt
            mvc.perform(get("/v1/rentals/{reference}", reference))
                    .andExpect(status().isNotFound());
        }

        @Test
        void shouldReturnNotFoundGivenUnknownCollectionReference() throws Exception {
            // given: a reference that has never been booked
            var reference = randomReference();

            // when/then: collecting against that reference returns not found
            mvc.perform(post("/v1/rentals/{reference}/collect", reference))
                    .andExpect(status().isNotFound());
        }
    }
}
