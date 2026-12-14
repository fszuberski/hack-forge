package com.fszuberski.partnerhub.applications;

import jakarta.validation.constraints.NotNull;

public record SubmissionRequest(@NotNull Integer expectedRevision) {}
