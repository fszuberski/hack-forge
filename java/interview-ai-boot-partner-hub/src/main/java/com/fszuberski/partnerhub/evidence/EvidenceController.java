package com.fszuberski.partnerhub.evidence;

import com.fszuberski.partnerhub.applications.ApplicationDirectory;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v2/partners/{partner}/applications/{reference}/evidence")
class EvidenceController {
    private final ApplicationDirectory directory;
    private final EvidenceStore store;

    EvidenceController(ApplicationDirectory directory, EvidenceStore store) {
        this.directory = directory;
        this.store = store;
    }

    @GetMapping
    List<EvidenceItem> list(@PathVariable String partner, @PathVariable String reference) {
        return store.history(directory.require(partner, reference).id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    void upload(@PathVariable String partner, @PathVariable String reference,
                @Valid @RequestBody UploadRequest request) {
        var application = directory.require(partner, reference);
        store.upload(application.id(), application.revision(), request.kind());
    }
}
