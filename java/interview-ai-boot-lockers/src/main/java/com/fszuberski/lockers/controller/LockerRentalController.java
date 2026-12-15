package com.fszuberski.lockers.controller;

import com.fszuberski.lockers.InvalidBookingException;
import com.fszuberski.lockers.LockerAlreadyOccupiedException;
import com.fszuberski.lockers.controller.dto.Confirmation;
import com.fszuberski.lockers.controller.dto.CreateRequest;
import com.fszuberski.lockers.service.LockerRentalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LockerRentalController {
    private final LockerRentalService service;

    public LockerRentalController(LockerRentalService service) {
        this.service = service;
    }

    @PostMapping("/v1/rentals")
    @ResponseStatus(HttpStatus.CREATED)
    Confirmation create(@Valid @RequestBody CreateRequest request) {
        return service.create(request);
    }

    @GetMapping("/v1/rentals/{reference}")
    Confirmation find(@PathVariable String reference) {
        return service.find(reference).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/v1/rentals/{reference}/collect")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void collect(@PathVariable String reference) {
        if (!service.collect(reference)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    record ErrorResponse(String message) {
    }

    @ExceptionHandler({NumberFormatException.class, InvalidBookingException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse invalidRequest() {
        return new ErrorResponse("Invalid booking");
    }

    @ExceptionHandler(LockerAlreadyOccupiedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    ErrorResponse lockerAlreadyOccupied() {
        return new ErrorResponse("Locker already occupied");
    }
}
