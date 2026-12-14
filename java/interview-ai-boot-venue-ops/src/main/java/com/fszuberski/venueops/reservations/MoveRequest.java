package com.fszuberski.venueops.reservations;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

record MoveRequest(@NotBlank String section, @NotNull Integer firstSeat) {}
