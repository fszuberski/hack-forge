package com.fszuberski.lockers.controller;

import com.fszuberski.lockers.controller.dto.Confirmation;
import com.fszuberski.lockers.controller.dto.CreateRequest;
import com.fszuberski.lockers.service.LockerRentalService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LockerRentalController {
    private final LockerRentalService service;

    public LockerRentalController(LockerRentalService service) {
        this.service = service;
    }

    @PostMapping("/v1/rentals")
    @ResponseStatus(HttpStatus.CREATED)
    Confirmation create(@RequestBody CreateRequest request) {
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

    record ErrorResponse(String message) {}

    @ExceptionHandler({NumberFormatException.class, DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse invalidRequest() {
        return new ErrorResponse("Invalid booking");
    }
}
