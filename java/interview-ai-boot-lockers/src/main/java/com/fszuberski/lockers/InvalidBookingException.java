package com.fszuberski.lockers;

public class InvalidBookingException extends RuntimeException {
    public InvalidBookingException(Throwable cause) {
        super("Invalid booking", cause);
    }
}
