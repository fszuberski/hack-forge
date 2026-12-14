package com.fszuberski.lockers.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRequest(@NotBlank String name, String station, String lockerNumber) {}
