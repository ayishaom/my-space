
package com.orbic.backend.reminder;

import com.orbic.backend.auth.User;
import com.orbic.backend.auth.UserRepository;
import com.orbic.backend.task.Task;
import com.orbic.backend.task.TaskPriority;
import com.orbic.backend.task.TaskRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ReminderOwnershipIntegrationTest {

    @Autowired
    private ReminderService reminderService;

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void usersOnlySeeTheirOwnReminders() {
        User userA = createUser("reminder-list-a@orbic.test");
        User userB = createUser("reminder-list-b@orbic.test");

        Reminder reminderA = createReminder(userA, "User A reminder");
        Reminder reminderB = createReminder(userB, "User B reminder");

        try {
            authenticateAs(userA);

            var remindersA = reminderService.getActiveReminders();

            assertTrue(remindersA.stream()
                    .anyMatch(r -> r.id().equals(reminderA.getId())));

            assertFalse(remindersA.stream()
                    .anyMatch(r -> r.id().equals(reminderB.getId())));

            authenticateAs(userB);

            var remindersB = reminderService.getActiveReminders();

            assertTrue(remindersB.stream()
                    .anyMatch(r -> r.id().equals(reminderB.getId())));

            assertFalse(remindersB.stream()
                    .anyMatch(r -> r.id().equals(reminderA.getId())));

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void userCannotDismissAnotherUsersReminder() {
        User userA = createUser("reminder-dismiss-a@orbic.test");
        User userB = createUser("reminder-dismiss-b@orbic.test");

        Reminder reminderB = createReminder(userB, "Protected reminder");

        try {
            authenticateAs(userA);

            ResponseStatusException exception = assertThrows(
                    ResponseStatusException.class,
                    () -> reminderService.dismissReminder(
                            reminderB.getId()
                    )
            );

            assertEquals(404, exception.getStatusCode().value());

            Reminder unchanged = reminderRepository
                    .findById(reminderB.getId())
                    .orElseThrow();

            assertFalse(unchanged.isDismissed());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private User createUser(String email) {
        return userRepository.save(
                new User(email, "test-hash")
        );
    }

    private Reminder createReminder(User user, String title) {
        Task task = new Task(
                title,
                "Reminder ownership test",
                LocalDate.now(),
                TaskPriority.MEDIUM,
                null
        );

        task.setUser(user);
        taskRepository.saveAndFlush(task);

        Reminder reminder = new Reminder(
                task,
                ReminderType.DUE_TODAY,
                "Due today: " + title
        );

        return reminderRepository.saveAndFlush(reminder);
    }

    private void authenticateAs(User user) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        List.of()
                )
        );
    }
}
