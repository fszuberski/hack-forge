package com.fszuberski.venueops.reservations;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v2/reservations/{reference}")
class ReservationController {
    private final ReservationService service;

    ReservationController(ReservationService service) {
        this.service = service;
    }

    @GetMapping
    ReservationView find(@PathVariable String reference) {
        return service.details(reference);
    }

    @PostMapping("/move")
    ReservationView move(@PathVariable String reference, @Valid @RequestBody MoveRequest request) {
        return service.move(reference, request);
    }
}
