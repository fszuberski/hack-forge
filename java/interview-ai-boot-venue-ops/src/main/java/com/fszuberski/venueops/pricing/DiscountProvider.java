package com.fszuberski.venueops.pricing;

interface DiscountProvider {
    int percentOff(String voucher);
}
