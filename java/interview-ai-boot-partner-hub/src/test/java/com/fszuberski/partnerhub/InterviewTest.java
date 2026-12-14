package com.fszuberski.partnerhub;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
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

@SpringBootTest
@AutoConfigureMockMvc
@Tag("interview")
class InterviewTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate db;

    @Nested
    class Submission {
        @ParameterizedTest
        @CsvSource({"DRAFT,2", "APPROVED,3", "IN_REVIEW,3"})
        void shouldKeepCaseUnchangedGivenAConflictingSubmission(String state, int expected) throws Exception {
            // given: a fully documented case at revision three
            var ref = createCase(state);

            // when: the partner submits an outdated or ineligible case
            var response = mvc.perform(post(path(ref) + "/submit").contentType(APPLICATION_JSON)
                    .content("{\"expectedRevision\":" + expected + "}"));

            // then: conflicts do not advance the revision or publish a timeline event
            response.andExpect(status().isConflict());
            mvc.perform(get(path(ref))).andExpect(jsonPath("$.revision").value(3))
                    .andExpect(jsonPath("$.state").value(state));
            mvc.perform(get(path(ref) + "/timeline")).andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void shouldRejectSubmissionGivenANewerPendingReplacement() throws Exception {
            // given: a pending address upload follows an earlier verified one in the same revision
            var ref = createCase("CHANGES_REQUESTED");
            mvc.perform(post(path(ref) + "/evidence").contentType(APPLICATION_JSON)
                    .content("{\"kind\":\"ADDRESS\"}")).andExpect(status().isAccepted());

            // when: the partner tries to resubmit
            var result = mvc.perform(post(path(ref) + "/submit").contentType(APPLICATION_JSON)
                    .content("{\"expectedRevision\":3}"));

            // then: a historical verification is insufficient
            result.andExpect(status().isUnprocessableEntity());
            mvc.perform(get(path(ref))).andExpect(jsonPath("$.state").value("CHANGES_REQUESTED"));
        }

        @Test
        void shouldPublishTheNewRevisionGivenAResubmission() throws Exception {
            // given: the latest evidence for both kinds is verified
            var ref = createCase("CHANGES_REQUESTED");

            // when: the partner resubmits revision three
            mvc.perform(post(path(ref) + "/submit").contentType(APPLICATION_JSON)
                    .content("{\"expectedRevision\":3}")).andExpect(status().isOk());

            // then: the customer timeline identifies the resulting revision
            mvc.perform(get(path(ref) + "/timeline")).andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].eventType").value("SUBMITTED"))
                    .andExpect(jsonPath("$[0].revision").value(4));
        }
    }

    private String path(String ref) {
        return "/v2/partners/orbit/applications/" + ref;
    }

    private String createCase(String state) {
        var ref = UUID.randomUUID().toString();
        db.update("""
                INSERT INTO partner_application(partner, reference, legal_name, state, revision)
                VALUES ('orbit', ?, 'Sample', ?, 3)
                """, ref, state);
        for (String kind : List.of("REGISTRATION", "ADDRESS")) {
            db.update("""
                    INSERT INTO evidence(application_id, revision, kind, verdict)
                    SELECT id, revision, ?, 'VERIFIED' FROM partner_application
                    WHERE partner = 'orbit' AND reference = ?
                    """, kind, ref);
        }
        return ref;
    }
}
