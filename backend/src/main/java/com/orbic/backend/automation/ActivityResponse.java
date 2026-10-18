package com.orbic.backend.automation;

import java.time.Instant;

public record ActivityResponse(
        Long id,
        Long applicationId,
        String ruleKey,
        Long taskId,
        String taskTitle,
        Instant executedAt
) {
}