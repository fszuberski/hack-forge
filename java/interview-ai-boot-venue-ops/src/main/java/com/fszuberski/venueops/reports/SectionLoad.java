package com.fszuberski.venueops.reports;

record SectionLoad(String sectionCode, int capacity, int occupied) {
    public int getFree() {
        return capacity - occupied;
    }
}
