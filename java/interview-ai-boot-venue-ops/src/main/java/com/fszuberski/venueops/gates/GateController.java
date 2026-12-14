package com.fszuberski.venueops.gates;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class GateController {
    private final GateService service;

    GateController(GateService service) {
        this.service = service;
    }

    @PostMapping("/gates/{gate}/admissions/{reference}")
    @ResponseStatus(HttpStatus.CREATED)
    Admission admit(@PathVariable String gate, @PathVariable String reference) {
        if (!Set.of("north", "south").contains(gate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return service.admit(reference, gate);
    }
}
