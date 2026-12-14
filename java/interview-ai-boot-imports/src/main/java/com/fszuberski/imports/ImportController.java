package com.fszuberski.imports;

import java.util.List;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ImportController {
    private final ImportService service;

    ImportController(ImportService service) {
        this.service = service;
    }

    @PostMapping("/partners/{partner}/imports")
    List<ImportService.Result> upload(@PathVariable String partner, @RequestBody List<Customer> rows) {
        return service.upload(partner, rows);
    }
}
