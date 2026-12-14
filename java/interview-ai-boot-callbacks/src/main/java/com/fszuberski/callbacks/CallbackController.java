package com.fszuberski.callbacks;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class CallbackController {
    private final CaseStore store;

    CallbackController(CaseStore store) {
        this.store = store;
    }

    record Callback(long revision, String verdict) {}

    @PostMapping("/cases/{id}/callbacks")
    Snapshot receive(@PathVariable String id, @RequestBody Callback event) {
        return store.overwrite(id, event.revision(), event.verdict())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/cases/{id}")
    Snapshot find(@PathVariable String id) {
        return store.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
