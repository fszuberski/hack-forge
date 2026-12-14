package com.fszuberski.partnerhub.direct;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/applications/{reference}")
class DirectSubmissionController {
    private final DirectSubmissionService submissions;

    DirectSubmissionController(DirectSubmissionService submissions) {
        this.submissions = submissions;
    }

    @GetMapping
    DirectReceipt lookup(@PathVariable String reference) {
        return submissions.lookup(reference);
    }

    @PostMapping("/submit")
    DirectReceipt submit(@PathVariable String reference) {
        return submissions.submit(reference);
    }
}
