
package com.orbic.backend.reminder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    boolean existsByTaskIdAndReminderType(
            Long taskId,
            ReminderType reminderType
    );

    List<Reminder> findByDismissedFalseAndTask_User_IdOrderByCreatedAtDesc(
            Long userId
    );

    Optional<Reminder> findByIdAndTask_User_Id(
            Long id,
            Long userId
    );

    List<Reminder> findByTaskId(Long taskId);
}
