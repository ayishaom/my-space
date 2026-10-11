package com.orbic.backend.application;

import jakarta.validation.constraints.NotNull;

public record UpdateApplicationRequest(
    @NotNull ApplicationStatus status,
    String notes
) {}