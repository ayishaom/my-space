
package com.orbic.backend.reminder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    boolean existsByTaskIdAndReminderType(
            Long taskId,
            ReminderType reminderType
    );

    List<Reminder> findByDismissedFalseOrderByCreatedAtDesc();

    List<Reminder> findByTaskId(Long taskId);
}
