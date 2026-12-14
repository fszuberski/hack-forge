package com.fszuberski.venueops.programme;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v2/programme")
class ProgrammeController {
    private final Programme programme;

    ProgrammeController(Programme programme) {
        this.programme = programme;
    }

    @GetMapping
    List<Performance> all() {
        return programme.listings();
    }

    @GetMapping("/{show}/sections/{section}")
    Section section(@PathVariable String show, @PathVariable String section) {
        return programme.section(show, section);
    }
}
