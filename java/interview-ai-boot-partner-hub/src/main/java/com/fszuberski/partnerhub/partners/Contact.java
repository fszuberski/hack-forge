package com.fszuberski.partnerhub.partners;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record Contact(@NotBlank @Size(max = 20) String channel, @NotBlank @Size(max = 120) String destination) {}
