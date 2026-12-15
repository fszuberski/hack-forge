package com.fszuberski.lockers.controller.dto;

import com.fszuberski.lockers.RentalState;

public record Confirmation(String reference, String name, String station, String lockerNumber, RentalState state) {
}
