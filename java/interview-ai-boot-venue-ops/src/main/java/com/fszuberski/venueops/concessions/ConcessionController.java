package com.fszuberski.venueops.concessions;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ConcessionController {
    private final ConcessionService concessions;

    ConcessionController(ConcessionService concessions) {
        this.concessions = concessions;
    }

    @GetMapping("/v2/snacks")
    List<MenuItem> menu() {
        return concessions.menu();
    }

    @PostMapping("/v2/reservations/{reference}/snacks")
    @ResponseStatus(HttpStatus.CREATED)
    OrderReceipt order(@PathVariable String reference, @Valid @RequestBody SnackRequest request) {
        return concessions.order(reference, request);
    }
}
