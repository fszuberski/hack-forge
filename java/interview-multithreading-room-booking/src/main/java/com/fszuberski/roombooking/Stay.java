package com.fszuberski.roombooking;

import java.time.LocalDate;

public record Stay(LocalDate in, LocalDate out) {

    public Stay {
        if (in == null) {
            throw new IllegalArgumentException();
        }

        if (out == null) {
            throw new IllegalArgumentException();
        }

        if (in.isEqual(out)) {
            throw new IllegalArgumentException();
        }

        if (in.isAfter(out)) {
            throw new IllegalArgumentException();
        }

    }
}
