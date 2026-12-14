package com.fszuberski.partnerhub.partners;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v2/partners/{partner}")
class PartnerController {
    private final PartnerService service;

    PartnerController(PartnerService service) {
        this.service = service;
    }

    @GetMapping
    PartnerProfile profile(@PathVariable String partner) {
        return service.profile(partner);
    }

    @GetMapping("/contacts")
    List<Contact> contacts(@PathVariable String partner) {
        return service.contacts(partner);
    }

    @PutMapping("/contacts")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void replace(@PathVariable String partner, @Valid @RequestBody Contact contact) {
        service.replace(partner, contact);
    }
}
