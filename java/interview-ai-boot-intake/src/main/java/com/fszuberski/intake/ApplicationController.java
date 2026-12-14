package com.fszuberski.intake;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class ApplicationController {
    private final ApplicationService service;

    ApplicationController(ApplicationService service) {
        this.service = service;
    }

    record Submission(String reference, String name) {}

    @PostMapping("/partners/{partner}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    Receipt submit(@PathVariable String partner, @RequestBody Submission request) {
        return service.create(partner, request.reference(), request.name());
    }

    @GetMapping("/partners/{partner}/applications/{id}")
    Receipt find(@PathVariable String partner, @PathVariable long id) {
        return service.find(partner, id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
