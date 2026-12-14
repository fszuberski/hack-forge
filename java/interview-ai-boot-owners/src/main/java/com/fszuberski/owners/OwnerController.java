package com.fszuberski.owners;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OwnerController {
    private final OwnerService service;

    OwnerController(OwnerService service) {
        this.service = service;
    }

    @GetMapping("/companies/{company}/owners")
    List<Owner> list(@PathVariable String company) {
        return service.list(company);
    }

    @PutMapping("/companies/{company}/owners")
    List<Owner> replace(@PathVariable String company, @RequestBody List<Owner> owners) {
        service.replace(company, owners);
        return service.list(company);
    }
}
