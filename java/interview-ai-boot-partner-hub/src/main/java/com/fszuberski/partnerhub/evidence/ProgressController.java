package com.fszuberski.partnerhub.evidence;

import com.fszuberski.partnerhub.applications.ApplicationDirectory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ProgressController {
    private final ApplicationDirectory directory;
    private final EvidenceStore store;

    ProgressController(ApplicationDirectory directory, EvidenceStore store) {
        this.directory = directory;
        this.store = store;
    }

    @GetMapping("/v2/partners/{partner}/applications/{reference}/progress")
    UploadProgress progress(@PathVariable String partner, @PathVariable String reference) {
        var application = directory.require(partner, reference);
        return UploadProgress.from(store.history(application.id()));
    }
}
