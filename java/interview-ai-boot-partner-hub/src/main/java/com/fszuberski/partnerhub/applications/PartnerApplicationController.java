package com.fszuberski.partnerhub.applications;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v2/partners/{partner}/applications/{reference}")
class PartnerApplicationController {
    private final ApplicationDirectory directory;
    private final SubmissionService submissions;

    PartnerApplicationController(ApplicationDirectory directory, SubmissionService submissions) {
        this.directory = directory;
        this.submissions = submissions;
    }

    @GetMapping
    ApplicationView getApplication(@PathVariable String partner, @PathVariable String reference) {
        return directory.require(partner, reference).view();
    }

    @PostMapping("/submit")
    ApplicationView submit(@PathVariable String partner, @PathVariable String reference,
                           @Valid @RequestBody SubmissionRequest request) {
        return submissions.submit(partner, reference, request);
    }
}
