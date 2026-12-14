package com.fszuberski.search;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SearchController {
    private final CaseSearch search;

    SearchController(CaseSearch search) {
        this.search = search;
    }

    @GetMapping("/partners/{partner}/cases")
    CaseSearch.Page cases(@PathVariable String partner, @RequestParam(defaultValue = "20") int limit) {
        return search.firstPage(partner, limit);
    }
}
