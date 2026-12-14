package com.fszuberski.lockers;

import java.util.UUID;
import org.junit.jupiter.api.Tag;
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

@Tag("interview")
@SpringBootTest
@AutoConfigureMockMvc
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Test
    void shouldPreserveTheReceiptGivenCollectedLuggage() throws Exception {
        // given: an active rental with a known reference
        var ref = UUID.randomUUID().toString().replace("-", "");
        db.update("INSERT INTO locker_rental(reference, name, station, locker_number) VALUES (?, 'Ana', 'east', 8)", ref);

        // when: the passenger collects the luggage
        mvc.perform(post("/v1/rentals/{ref}/collect", ref)).andExpect(status().isNoContent());

        // then: the original reference still resolves to a collected receipt
        mvc.perform(get("/v1/rentals/{ref}", ref)).andExpect(status().isOk())
                .andExpect(jsonPath("$.state").value("COLLECTED"));
    }

    @Test
    void shouldReportConflictGivenAnOccupiedLocker() throws Exception {
        // given: the locker has an active rental
        var body = "{\"name\":\"Ada\",\"station\":\"south\",\"lockerNumber\":\"7\"}";
        mvc.perform(post("/v1/rentals").contentType(APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        // when: a different passenger asks for the same locker
        var result = mvc.perform(post("/v1/rentals").contentType(APPLICATION_JSON)
                .content(body.replace("Ada", "Sam")));

        // then: distinguish occupied lockers from malformed requests
        result.andExpect(status().isConflict());
    }
}
