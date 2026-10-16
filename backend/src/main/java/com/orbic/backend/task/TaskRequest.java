
package com.orbic.backend.task;

import java.time.LocalDate;

public record TaskRequest(
        String title,
        String description,
        LocalDate dueDate,
        TaskPriority priority,
        Long applicationId
) {
}
