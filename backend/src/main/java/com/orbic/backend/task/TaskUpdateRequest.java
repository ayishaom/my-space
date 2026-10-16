
package com.orbic.backend.task;

import java.time.LocalDate;

public record TaskUpdateRequest(
        String title,
        String description,
        LocalDate dueDate,
        TaskPriority priority,
        Boolean completed
) {
}
