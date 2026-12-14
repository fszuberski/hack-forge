package com.fszuberski.venueops.concessions;

import jakarta.validation.constraints.NotBlank;

record SnackRequest(@NotBlank String sku, int quantity) {}
