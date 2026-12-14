package com.fszuberski.workshops.controller;

import com.fszuberski.workshops.controller.dto.Confirmation;
import com.fszuberski.workshops.controller.dto.CreateRequest;
import com.fszuberski.workshops.service.EnrolmentService;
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
public class EnrolmentController {
    private final EnrolmentService service;

    public EnrolmentController(EnrolmentService service) {
        this.service = service;
    }

    @PostMapping("/v1/enrolments")
    @ResponseStatus(HttpStatus.CREATED)
    Confirmation create(@RequestBody CreateRequest request) {
        return service.create(request);
    }

    @GetMapping("/v1/workshops/{code}/roster")
    List<String> roster(@PathVariable String code) {
        return service.roster(code);
    }

    record ErrorResponse(String message) {}

    @ExceptionHandler({NumberFormatException.class, DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    ErrorResponse invalidRequest() {
        return new ErrorResponse("Invalid booking");
    }
}
