
package com.orbic.backend.reminder;

import com.orbic.backend.auth.User;
import com.orbic.backend.auth.UserRepository;
import com.orbic.backend.task.Task;
import com.orbic.backend.task.TaskPriority;
import com.orbic.backend.task.TaskRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ReminderGenerationIntegrationTest {

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void repeatedGenerationDoesNotCreateDuplicateReminders() {
        Task task = createTask(
                "Duplicate prevention",
                LocalDate.now(),
                false
        );

        reminderService.generateReminders();

        List<Reminder> afterFirstRun = remindersFor(task);

        assertEquals(1, afterFirstRun.size());
        assertEquals(
                ReminderType.DUE_TODAY,
                afterFirstRun.get(0).getReminderType()
        );

        Long originalReminderId = afterFirstRun.get(0).getId();

        reminderService.generateReminders();

        List<Reminder> afterSecondRun = remindersFor(task);

        assertEquals(1, afterSecondRun.size());
        assertEquals(
                originalReminderId,
                afterSecondRun.get(0).getId()
        );
    }

    @Test
    void completedTasksAndTasksWithoutDueDatesAreSkipped() {
        Task completed = createTask(
                "Completed task",
                LocalDate.now(),
                true
        );

        Task noDueDate = createTask(
                "No due date",
                null,
                false
        );

        reminderService.generateReminders();

        assertTrue(remindersFor(completed).isEmpty());
        assertTrue(remindersFor(noDueDate).isEmpty());
    }

    @Test
    void tasksOutsideReminderWindowAreSkipped() {
        Task task = createTask(
                "Far future task",
                LocalDate.now().plusDays(8),
                false
        );

        reminderService.generateReminders();

        assertTrue(remindersFor(task).isEmpty());
    }

    @Test
    void generatesCorrectReminderTypesForDeadlines() {
        LocalDate today = LocalDate.now();

        Task upcoming = createTask(
                "Upcoming task",
                today.plusDays(7),
                false
        );

        Task dueToday = createTask(
                "Due today task",
                today,
                false
        );

        Task overdue = createTask(
                "Overdue task",
                today.minusDays(1),
                false
        );

        reminderService.generateReminders();

        assertReminderType(upcoming, ReminderType.UPCOMING);
        assertReminderType(dueToday, ReminderType.DUE_TODAY);
        assertReminderType(overdue, ReminderType.OVERDUE);
    }

    private Task createTask(
            String title,
            LocalDate dueDate,
            boolean completed
    ) {
        User user = userRepository.save(
                new User(
                        "reminder-" + UUID.randomUUID()
                                + "@orbic.test",
                        "test-hash"
                )
        );

        Task task = new Task(
                title,
                "Reminder generation reliability test",
                dueDate,
                TaskPriority.MEDIUM,
                null
        );

        task.setUser(user);
        task.setCompleted(completed);

        return taskRepository.saveAndFlush(task);
    }

    private List<Reminder> remindersFor(Task task) {
        return reminderRepository.findAll()
                .stream()
                .filter(reminder ->
                        reminder.getTask()
                                .getId()
                                .equals(task.getId())
                )
                .toList();
    }

    private void assertReminderType(
            Task task,
            ReminderType expectedType
    ) {
        List<Reminder> reminders = remindersFor(task);

        assertEquals(
                1,
                reminders.size(),
                "Expected exactly one reminder for task: "
                        + task.getId()
        );

        assertEquals(
                expectedType,
                reminders.get(0).getReminderType()
        );
    }
}
