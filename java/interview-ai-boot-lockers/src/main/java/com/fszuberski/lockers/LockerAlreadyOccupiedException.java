package com.fszuberski.lockers;

public class LockerAlreadyOccupiedException extends RuntimeException {
    public LockerAlreadyOccupiedException(Throwable cause) {
        super("Locker already occupied", cause);
    }
}
