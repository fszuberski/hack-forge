package com.fszuberski.venueops.pricing;

import java.util.Map;
import org.springframework.stereotype.Component;

@Component
class LocalPromotions implements DiscountProvider {
    private final Map<String, Integer> rates = Map.of("FAMILY", 15, "EARLY", 10);

    @Override
    public int percentOff(String voucher) {
        return rates.getOrDefault(voucher, 0);
    }
}
