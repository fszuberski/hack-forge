package com.fszuberski.venueops.pricing;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class QuoteController {
    private final PricingService pricing;

    QuoteController(PricingService pricing) {
        this.pricing = pricing;
    }

    @GetMapping("/v2/programme/{show}/quotes")
    Quote quote(@PathVariable String show, @RequestParam String section, @RequestParam int seats,
                @RequestParam(defaultValue = "") String voucher) {
        return pricing.quote(show, section, seats, voucher);
    }
}
