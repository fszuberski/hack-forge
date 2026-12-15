package com.fszuberski.cinema.repository;

public class SeatAlreadyBookedException extends RuntimeException {
    public SeatAlreadyBookedException(Throwable cause) {
        super("Seat already booked", cause);
    }
}
