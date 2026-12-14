package com.fszuberski.partnerhub.notes;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record NewNote(@NotBlank @Size(max = 40) String author, @NotBlank @Size(max = 500) String body,
               boolean internalOnly) {}
