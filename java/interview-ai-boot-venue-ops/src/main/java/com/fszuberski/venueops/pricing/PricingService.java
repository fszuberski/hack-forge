package com.fszuberski.venueops.pricing;

import com.fszuberski.venueops.programme.Programme;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
class PricingService {
    private final Programme programme;
    private final DiscountProvider discounts;

    PricingService(Programme programme, DiscountProvider discounts) {
        this.programme = programme;
        this.discounts = discounts;
    }

    Quote quote(String show, String section, int seats, String voucher) {
        var area = programme.section(show, section);
        if (seats < 1 || seats > area.capacity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        if (!programme.performance(show).saleOpen()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Sales closed");
        }
        return Quote.calculate(area.priceCents(), seats, discounts.percentOff(voucher));
    }
}
