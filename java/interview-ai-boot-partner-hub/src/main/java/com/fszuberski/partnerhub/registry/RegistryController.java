package com.fszuberski.partnerhub.registry;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/ops/registry/{number}")
class RegistryController {
    private final CompanyRegistry registry;

    RegistryController(CompanyRegistry registry) {
        this.registry = registry;
    }

    @GetMapping
    CompanyProfile find(@PathVariable String number) {
        return registry.find(number).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/compare")
    RegistryCheck compare(@PathVariable String number, @RequestParam String name) {
        return RegistryCheck.compare(find(number), name);
    }
}
