package com.fszuberski.checklist;

import java.time.LocalDate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ChecklistController {
    private final ChecklistService service;

    ChecklistController(ChecklistService service) {
        this.service = service;
    }

    @GetMapping("/applicants/{id}/checklist")
    ChecklistService.Report checklist(@PathVariable String id, @RequestParam LocalDate on) {
        return service.evaluate(id, on);
    }
}
