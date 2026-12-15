package com.fszuberski.lockers.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fszuberski.lockers.repository.LockerRental;
import com.fszuberski.lockers.repository.LockerRentalRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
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
    @Autowired
    JdbcTemplate db;

    @Nested
    class Create {
        @Test
        void shouldPersistBookingGivenAvailableSpace() throws Exception {
            // given: the customer requests a free locker
            var station = "north";
            var lockerNumber = 4;

            // when: the customer receives a public reference for an active rental
            var result = postRental("Ada", station, lockerNumber)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.name").value("Ada"))
                    .andExpect(jsonPath("$.state").value("ACTIVE"))
                    .andReturn();

            // then: the committed rental and its receipt both report the active state
            var reference = referenceFrom(result);
            var saved = repository.findByReference(reference).orElseThrow();
            assertThat(saved.getName()).isEqualTo("Ada");
            assertThat(saved.getStation()).isEqualTo(station);
            assertThat(saved.getLockerNumber()).isEqualTo(lockerNumber);
            assertThat(saved.getCreatedAt()).isNotNull();
            assertThat(rentalsByReference(reference)).singleElement()
                    .satisfies(row -> assertThat(row).containsEntry("state", "ACTIVE"));
            mvc.perform(get("/v1/rentals/{reference}", reference))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.state").value("ACTIVE"));
        }

        @Test
        void shouldReturnConflictGivenAnOccupiedLocker() throws Exception {
            // given: Ada already rents the requested locker
            var reference = randomReference();
            var station = "east";
            var lockerNumber = 4;
            repository.save(new LockerRental(reference, "Ada", station, lockerNumber));

            // when: Sam requests the same locker
            var result = postRental("Sam", station, lockerNumber);

            // then: Sam gets a conflict and Ada's rental remains
            result.andExpect(status().isConflict());
            var saved = repository.findByReference(reference).orElseThrow();
            assertThat(saved.getName()).isEqualTo("Ada");
        }

        @Test
        void shouldReturnBadRequestGivenValidationFails() throws Exception {
            // given: the requested locker is free but the customer name is empty
            var station = "north";
            var lockerNumber = 5;

            // when/then: creating a rental with an empty name returns bad request
            postRental("", station, lockerNumber).andExpect(status().isBadRequest());
        }

        @Test
        void shouldCreateActiveRentalGivenPreviousRentalWasCollected() throws Exception {
            // given: the passenger has collected the previous rental for this locker
            var previousReference = randomReference();
            var station = "west";
            var lockerNumber = 5;
            repository.save(new LockerRental(previousReference, "Ada", station, lockerNumber));
            mvc.perform(post("/v1/rentals/{reference}/collect", previousReference))
                    .andExpect(status().isNoContent());

            // when: the next passenger successfully rents the same locker
            var result = postRental("Sam", station, lockerNumber)
                    .andExpect(status().isCreated())
                    .andReturn();

            // then: a new active rental and the original collected receipt both remain
            var newReference = referenceFrom(result);
            assertThat(newReference).isNotEqualTo(previousReference);
            assertThat(rentalsAt(station, lockerNumber))
                    .extracting(row -> row.get("reference"), row -> row.get("state"))
                    .containsExactlyInAnyOrder(tuple(previousReference, "COLLECTED"), tuple(newReference, "ACTIVE"));
        }
    }

    @Nested
    class Get {
        @Test
        void shouldReturnNotFoundGivenUnknownReference() throws Exception {
            // given: a reference that has never been booked
            var reference = randomReference();

            // when/then: looking up that reference returns not found
            mvc.perform(get("/v1/rentals/{reference}", reference))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class Collect {
        @Test
        void shouldPreserveCollectedReceiptGivenRepeatedCollection() throws Exception {
            // given: an active rental with a known reference
            var reference = randomReference();
            repository.save(new LockerRental(reference, "Ada", "west", 4));

            // when: the passenger collects their luggage for the first time
            mvc.perform(post("/v1/rentals/{reference}/collect", reference))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));

            // then: the original receipt is persisted as collected
            var collectedRows = rentalsByReference(reference);
            assertThat(collectedRows).singleElement()
                    .satisfies(row -> assertThat(row).containsEntry("state", "COLLECTED"));

            // when: the same collection is submitted again
            mvc.perform(post("/v1/rentals/{reference}/collect", reference))
                    .andExpect(status().isNoContent())
                    .andExpect(content().string(""));

            // then: the database row is unchanged and the receipt is still available
            assertThat(rentalsByReference(reference)).containsExactlyElementsOf(collectedRows);
            mvc.perform(get("/v1/rentals/{reference}", reference))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.reference").value(reference))
                    .andExpect(jsonPath("$.name").value("Ada"))
                    .andExpect(jsonPath("$.state").value("COLLECTED"));
        }

        @Test
        void shouldLeaveNewRentalActiveGivenReplayOfOldCollection() throws Exception {
            // given: a second passenger rents the locker after the first passenger collects
            var previousReference = randomReference();
            var station = "west";
            var lockerNumber = 6;
            repository.save(new LockerRental(previousReference, "Ada", station, lockerNumber));
            mvc.perform(post("/v1/rentals/{reference}/collect", previousReference))
                    .andExpect(status().isNoContent());
            var result = postRental("Sam", station, lockerNumber)
                    .andExpect(status().isCreated())
                    .andReturn();
            var newReference = referenceFrom(result);

            // when: the desk resubmits collection for the original receipt
            mvc.perform(post("/v1/rentals/{reference}/collect", previousReference))
                    .andExpect(status().isNoContent());

            // then: the old receipt remains collected and the new rental is still active
            mvc.perform(get("/v1/rentals/{reference}", previousReference))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.state").value("COLLECTED"));
            mvc.perform(get("/v1/rentals/{reference}", newReference))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.state").value("ACTIVE"));

            // when: the second passenger collects their luggage
            mvc.perform(post("/v1/rentals/{reference}/collect", newReference))
                    .andExpect(status().isNoContent());

            // then: both collected receipts are retained for the same locker
            assertThat(rentalsAt(station, lockerNumber))
                    .extracting(row -> row.get("reference"), row -> row.get("state"))
                    .containsExactlyInAnyOrder(tuple(previousReference, "COLLECTED"), tuple(newReference, "COLLECTED"));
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

    private ResultActions postRental(String name, String station, int lockerNumber) throws Exception {
        var body = json.createObjectNode()
                .put("name", name)
                .put("station", station)
                .put("lockerNumber", String.valueOf(lockerNumber));
        return mvc.perform(post("/v1/rentals")
                .contentType(APPLICATION_JSON)
                .content(body.toString()));
    }

    private String referenceFrom(MvcResult result) throws IOException {
        return json.readTree(result.getResponse().getContentAsByteArray()).required("reference").asText();
    }

    private List<Map<String, Object>> rentalsByReference(String reference) {
        return db.queryForList("SELECT * FROM locker_rental WHERE reference = ?", reference);
    }

    private List<Map<String, Object>> rentalsAt(String station, int lockerNumber) {
        return db.queryForList("SELECT * FROM locker_rental WHERE station = ? AND locker_number = ?", station, lockerNumber);
    }

    private static String randomReference() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
