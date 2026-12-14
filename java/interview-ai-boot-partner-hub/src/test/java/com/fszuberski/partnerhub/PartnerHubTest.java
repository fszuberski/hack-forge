package com.fszuberski.partnerhub;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PartnerHubTest {
    @Autowired MockMvc mvc;

    @Nested
    class Applications {
        @Test
        void shouldQueueDirectApplicationGivenMatchingPartnerReference() throws Exception {
            // given: direct and embedded customers share the public reference app-17
            var direct = "/v1/applications/app-17/submit";

            // when: the direct customer submits
            mvc.perform(post(direct)).andExpect(status().isOk()).andExpect(jsonPath("$.state").value("QUEUED"));

            // then: the embedded case is independent
            mvc.perform(get("/v2/partners/harbor/applications/app-17"))
                    .andExpect(jsonPath("$.state").value("CHANGES_REQUESTED"));
        }

        @Test
        void shouldEnterReviewGivenAReadyDraft() throws Exception {
            // given: both required documents exist on revision one
            var url = "/v2/partners/harbor/applications/app-19";

            // when: the partner submits that draft
            mvc.perform(post(url + "/submit").contentType(APPLICATION_JSON).content("{\"expectedRevision\":1}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.revision").value(2));

            // then: a separate read sees the committed state
            mvc.perform(get(url)).andExpect(jsonPath("$.state").value("IN_REVIEW"));
        }
    }

    @Nested
    class Operations {
        @Test
        void shouldExcludeInternalNotesGivenAPartnerReader() throws Exception {
            // given: the review team has left a public and a private note
            var url = "/v2/partners/harbor/applications/app-17/notes";

            // when: the partner opens the correspondence
            var notes = mvc.perform(get(url));

            // then: only the customer-facing request is visible
            notes.andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].body").value("Replace address evidence"));
        }

        @ParameterizedTest
        @CsvSource({"GB100,Northwind Trading,true,true", "DE200,Other,false,false"})
        void shouldCompareDeclaredNameGivenARegistrySnapshot(String number, String name,
                                                            boolean matches, boolean active) throws Exception {
            // given: a registration number known to the registry adapter
            var path = "/ops/registry/{number}/compare";

            // when: operations compares the declaration
            var result = mvc.perform(get(path, number).param("name", name));

            // then: name and trading status are reported independently
            result.andExpect(jsonPath("$.nameMatches").value(matches))
                    .andExpect(jsonPath("$.trading").value(active));
        }

        @Test
        void shouldIncludeOnlyPartnerCasesGivenAPortfolioRequest() throws Exception {
            // given: two partners and an unrelated direct application
            var partner = "harbor";

            // when: operations asks for Harbor's portfolio
            var report = mvc.perform(get("/ops/reports/{partner}/portfolio", partner));

            // then: only one of Harbor's three cases has been approved
            report.andExpect(jsonPath("$.total").value(3)).andExpect(jsonPath("$.open").value(2));
        }

        @Test
        void shouldReplaceOneChannelGivenUpdatedContactDetails() throws Exception {
            // given: Harbor already has an email contact
            var path = "/v2/partners/harbor/contacts";

            // when: the partner replaces the address for this channel
            mvc.perform(put(path).contentType(APPLICATION_JSON)
                    .content("{\"channel\":\"EMAIL\",\"destination\":\"new@example.invalid\"}"))
                    .andExpect(status().isNoContent());

            // then: the old address no longer appears
            mvc.perform(get(path)).andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].destination").value("new@example.invalid"));
        }

        @Test
        void shouldCountUploadedKindsGivenPendingAndHistoricEvidence() throws Exception {
            // given: one document exists for Orbit's app-17
            var url = "/v2/partners/orbit/applications/app-17";

            // when: a pending second kind arrives
            mvc.perform(post(url + "/evidence").contentType(APPLICATION_JSON)
                    .content("{\"kind\":\"REGISTRATION\"}")).andExpect(status().isAccepted());

            // then: progress counts uploads even before verification
            mvc.perform(get(url + "/progress")).andExpect(jsonPath("$.distinctKinds").value(2));
        }
    }
}
