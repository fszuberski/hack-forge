package com.fszuberski.cinema.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRequest(@NotBlank String name, String showCode, String seatRow, String seatNumber) {}
