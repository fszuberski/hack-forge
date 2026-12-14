package com.fszuberski.courts.controller;

import com.fszuberski.courts.controller.dto.Confirmation;
import com.fszuberski.courts.controller.dto.CreateRequest;
import com.fszuberski.courts.service.CourtReservationService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CourtReservationController {
    private final CourtReservationService service;

    public CourtReservationController(CourtReservationService service) {
        this.service = service;
    }

    @PostMapping("/v1/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    Confirmation create(@RequestBody CreateRequest request) {
        return service.create(request);
    }

    @GetMapping("/v1/courts/{court}/count")
    long count(@PathVariable String court) {
        return service.reservationCount(court);
    }

    record ErrorResponse(String message) {}

    @ExceptionHandler({NumberFormatException.class, DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse invalidRequest() {
        return new ErrorResponse("Invalid booking");
    }
}
