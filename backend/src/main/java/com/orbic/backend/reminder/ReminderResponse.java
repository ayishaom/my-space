
package com.orbic.backend.reminder;

import java.time.Instant;
import java.time.LocalDate;

public record ReminderResponse(
        Long id,
        Long taskId,
        String taskTitle,
        LocalDate dueDate,
        ReminderType reminderType,
        String message,
        boolean dismissed,
        Instant createdAt
) {
    public static ReminderResponse from(Reminder reminder) {
        return new ReminderResponse(
                reminder.getId(),
                reminder.getTask().getId(),
                reminder.getTask().getTitle(),
                reminder.getTask().getDueDate(),
                reminder.getReminderType(),
                reminder.getMessage(),
                reminder.isDismissed(),
                reminder.getCreatedAt()
        );
    }
}
