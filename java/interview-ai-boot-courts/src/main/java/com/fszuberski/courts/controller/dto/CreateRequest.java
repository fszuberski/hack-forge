package com.fszuberski.courts.controller.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRequest(@NotBlank String name, String court, String playDate, String startMinute, String endMinute) {}
