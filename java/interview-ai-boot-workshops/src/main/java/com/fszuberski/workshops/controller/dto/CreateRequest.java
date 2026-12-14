package com.fszuberski.workshops.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRequest(@NotBlank String name, String workshop, String memberCode, String seats) {}
