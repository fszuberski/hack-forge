package com.fszuberski.screening;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ScreeningController {
    private final ScreeningService service;

    ScreeningController(ScreeningService service) {
        this.service = service;
    }

    record Request(String identityRef, String registryRef) {}

    @PostMapping("/applicants/{id}/screen")
    ScreeningService.Decision screen(@PathVariable String id, @RequestBody Request request) {
        return service.screen(id, request.identityRef(), request.registryRef());
    }
}
