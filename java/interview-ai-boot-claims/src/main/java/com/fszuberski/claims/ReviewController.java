package com.fszuberski.claims;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class ReviewController {
    private final ReviewStore store;

    ReviewController(ReviewStore store) {
        this.store = store;
    }

    record Claim(String reviewer) {}

    @PostMapping("/reviews/{id}/claim")
    Review claim(@PathVariable String id, @RequestBody Claim claim) {
        return store.assign(id, claim.reviewer())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/reviews/{id}")
    Review find(@PathVariable String id) {
        return store.find(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
