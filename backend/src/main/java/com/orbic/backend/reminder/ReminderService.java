
package com.orbic.backend.reminder;

import com.orbic.backend.task.Task;
import com.orbic.backend.task.TaskRepository;
import com.orbic.backend.auth.CurrentUserService;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class ReminderService {

    private final ReminderRepository reminderRepository;
    private final TaskRepository taskRepository;
    private final JdbcTemplate jdbcTemplate;
    private final Clock clock;
    private final CurrentUserService currentUserService;

    public ReminderService(
            ReminderRepository reminderRepository,
            TaskRepository taskRepository,
            JdbcTemplate jdbcTemplate,
            CurrentUserService currentUserService
    ) {
        this.reminderRepository = reminderRepository;
        this.taskRepository = taskRepository;
        this.jdbcTemplate = jdbcTemplate;
         this.currentUserService = currentUserService;
        this.clock = Clock.systemDefaultZone();
    }

    @Transactional
    public int generateReminders() {
        LocalDate today = LocalDate.now(clock);
        int created = 0;

        List<Task> tasks = taskRepository.findAll();

        for (Task task : tasks) {
            if (task.isCompleted() || task.getDueDate() == null) {
                continue;
            }

            ReminderType type = determineType(task.getDueDate(), today);

            if (type == null) {
                continue;
            }

            String message = buildMessage(task, type);

            // Prevent duplicate reminders at the database level.
            int inserted = jdbcTemplate.update(
                    """
                    INSERT INTO reminders
                        (task_id, reminder_type, message)
                    VALUES (?, ?, ?)
                    ON CONFLICT (task_id, reminder_type)
                    DO NOTHING
                    """,
                    task.getId(),
                    type.name(),
                    message
            );

            created += inserted;
        }

        return created;
    }

    @Transactional(readOnly = true)
    public List<ReminderResponse> getActiveReminders() {
        LocalDate today = LocalDate.now(clock);

        Long userId = currentUserService.requireCurrentUser().getId();

        return reminderRepository
           .findByDismissedFalseAndTask_User_IdOrderByCreatedAtDesc(userId)
                .stream()
                .filter(reminder -> {
                    Task task = reminder.getTask();

                    if (task.isCompleted() || task.getDueDate() == null) {
                        return false;
                    }

                    ReminderType currentType =
                            determineType(task.getDueDate(), today);

                    return reminder.getReminderType() == currentType;
                })
                .map(ReminderResponse::from)
                .toList();
    }

    @Transactional
    public ReminderResponse dismissReminder(Long id) {
        Long userId = currentUserService.requireCurrentUser().getId();

        Reminder reminder = reminderRepository
                .findByIdAndTask_User_Id(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Reminder not found: " + id
                ));

        reminder.setDismissed(true);

        return ReminderResponse.from(reminderRepository.save(reminder));
    }

    private ReminderType determineType(
            LocalDate dueDate,
            LocalDate today
    ) {
        if (dueDate.isBefore(today)) {
            return ReminderType.OVERDUE;
        }

        if (dueDate.isEqual(today)) {
            return ReminderType.DUE_TODAY;
        }

        if (!dueDate.isAfter(today.plusDays(7))) {
            return ReminderType.UPCOMING;
        }

        return null;
    }

    private String buildMessage(Task task, ReminderType type) {
        return switch (type) {
            case UPCOMING ->
                    "Upcoming deadline: " + task.getTitle()
                    + " (due " + task.getDueDate() + ")";

            case DUE_TODAY ->
                    "Due today: " + task.getTitle();

            case OVERDUE ->
                    "Overdue task: " + task.getTitle();
        };
    }
}
