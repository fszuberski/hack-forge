package com.fszuberski.cabins.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRequest(@NotBlank String name, String sailing, String deck, String cabin) {}
