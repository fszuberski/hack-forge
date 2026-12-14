package com.fszuberski.venueops.reservations;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservation")
public class Reservation {
    @Id
    private String reference;
    private String performance;
    private int partySize;
    private String state;

    protected Reservation() {}

    public String reference() {
        return reference;
    }

    public String performance() {
        return performance;
    }

    public int partySize() {
        return partySize;
    }

    public boolean confirmed() {
        return "CONFIRMED".equals(state);
    }
}
