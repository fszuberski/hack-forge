package com.fszuberski.cinema.controller;

import com.fszuberski.cinema.controller.dto.Confirmation;
import com.fszuberski.cinema.controller.dto.CreateRequest;
import com.fszuberski.cinema.repository.InvalidBookingException;
import com.fszuberski.cinema.repository.SeatAlreadyBookedException;
import com.fszuberski.cinema.service.SeatBookingService;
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
public class SeatBookingController {
    private final SeatBookingService service;

    public SeatBookingController(SeatBookingService service) {
        this.service = service;
    }

    @PostMapping("/v1/bookings")
    @ResponseStatus(HttpStatus.CREATED)
    Confirmation create(@RequestBody CreateRequest request) {
        return service.create(request);
    }

    @GetMapping("/v1/bookings/{reference}")
    Confirmation find(@PathVariable String reference) {
        return service.find(reference).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    record ErrorResponse(String message) {}

    @ExceptionHandler(InvalidBookingException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse invalidRequest() {
        return new ErrorResponse("Invalid booking");
    }

    @ExceptionHandler(SeatAlreadyBookedException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    ErrorResponse seatAlreadyBooked() {
        return new ErrorResponse("Seat already booked");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    ErrorResponse integrityFailure() {
        return new ErrorResponse("Internal server error");
    }
}
