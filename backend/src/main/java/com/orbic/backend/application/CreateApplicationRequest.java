package com.orbic.backend.application;

import jakarta.validation.constraints.NotNull;

public record CreateApplicationRequest(
        @NotNull Long jobId,
        @NotNull ApplicationStatus status,
        String notes
) {
}
