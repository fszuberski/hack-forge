package com.fszuberski.partnerhub.evidence;

import jakarta.validation.constraints.NotBlank;

record UploadRequest(@NotBlank String kind) {}
