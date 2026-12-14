package com.fszuberski.venueops.pricing;

record Quote(int subtotalCents, int discountCents, int totalCents) {
    static Quote calculate(int unitPrice, int quantity, int percent) {
        int subtotal = Math.multiplyExact(unitPrice, quantity);
        int discount = subtotal * percent / 100;
        return new Quote(subtotal, discount, subtotal - discount);
    }
}
