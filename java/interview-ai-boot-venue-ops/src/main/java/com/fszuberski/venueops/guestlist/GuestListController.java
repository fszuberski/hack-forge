package com.fszuberski.venueops.guestlist;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/reservations/{reference}")
class GuestListController {
    private final GuestListService guests;

    GuestListController(GuestListService guests) {
        this.guests = guests;
    }

    @GetMapping
    GuestPass pass(@PathVariable String reference) {
        return guests.pass(reference);
    }

    @PostMapping("/move")
    GuestPass move(@PathVariable String reference, @Valid @RequestBody ZoneChange change) {
        return guests.move(reference, change.zone());
    }
}
