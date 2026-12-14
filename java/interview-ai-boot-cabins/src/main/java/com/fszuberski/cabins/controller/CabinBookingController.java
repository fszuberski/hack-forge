package com.fszuberski.cabins.controller;

import com.fszuberski.cabins.controller.dto.Confirmation;
import com.fszuberski.cabins.controller.dto.CreateRequest;
import com.fszuberski.cabins.service.CabinBookingService;
import java.util.List;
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
public class CabinBookingController {
    private final CabinBookingService service;

    public CabinBookingController(CabinBookingService service) {
        this.service = service;
    }

    @PostMapping("/v1/cabins")
    @ResponseStatus(HttpStatus.CREATED)
    Confirmation create(@RequestBody CreateRequest request) {
        return service.create(request);
    }

    @GetMapping("/v1/sailings/{sailing}/decks/{deck}/occupied")
    List<String> occupied(@PathVariable String sailing, @PathVariable int deck) {
        return service.occupied(sailing, deck);
    }

    record ErrorResponse(String message) {}

    @ExceptionHandler({NumberFormatException.class, DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse invalidRequest() {
        return new ErrorResponse("Invalid booking");
    }
}
