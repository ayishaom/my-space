
package com.orbic.backend.task;

import com.orbic.backend.application.Application;
import com.orbic.backend.application.ApplicationRepository;
import com.orbic.backend.application.ApplicationStatus;
import com.orbic.backend.auth.User;
import com.orbic.backend.auth.UserRepository;
import com.orbic.backend.job.Job;
import com.orbic.backend.job.JobRepository;
import com.orbic.backend.job.JobType;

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
class TaskOwnershipIntegrationTest {

    @Autowired
    private TaskService taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Test
    void usersCanOnlySeeTheirOwnTasks() {
        User userA = createUser("task-list-a@orbic.test");
        User userB = createUser("task-list-b@orbic.test");

        Task taskA = createTask(userA, "User A task");
        Task taskB = createTask(userB, "User B task");

        try {
            authenticateAs(userA);

            var tasksA = taskService.getAllTasks();

            assertTrue(tasksA.stream()
                    .anyMatch(t -> t.id().equals(taskA.getId())));

            assertFalse(tasksA.stream()
                    .anyMatch(t -> t.id().equals(taskB.getId())));

            assertEquals(
                    taskA.getId(),
                    taskService.getTaskById(taskA.getId()).id()
            );

            assertNotFound(() ->
                    taskService.getTaskById(taskB.getId()));

            authenticateAs(userB);

            var tasksB = taskService.getAllTasks();

            assertTrue(tasksB.stream()
                    .anyMatch(t -> t.id().equals(taskB.getId())));

            assertFalse(tasksB.stream()
                    .anyMatch(t -> t.id().equals(taskA.getId())));

            assertNotFound(() ->
                    taskService.getTaskById(taskA.getId()));

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void userCannotUpdateAnotherUsersTask() {
        User userA = createUser("task-update-a@orbic.test");
        User userB = createUser("task-update-b@orbic.test");

        Task taskB = createTask(userB, "Original task");

        try {
            authenticateAs(userA);

            assertNotFound(() ->
                    taskService.updateTask(
                            taskB.getId(),
                            new TaskUpdateRequest(
                                    "Unauthorized change",
                                    null,
                                    null,
                                    null,
                                    true
                            )
                    )
            );

            taskRepository.flush();

            Task unchanged = taskRepository
                    .findById(taskB.getId())
                    .orElseThrow();

            assertEquals("Original task", unchanged.getTitle());
            assertFalse(unchanged.isCompleted());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void userCannotDeleteAnotherUsersTask() {
        User userA = createUser("task-delete-a@orbic.test");
        User userB = createUser("task-delete-b@orbic.test");

        Task taskB = createTask(userB, "Protected task");

        try {
            authenticateAs(userA);

            assertNotFound(() ->
                    taskService.deleteTask(taskB.getId()));

            assertTrue(taskRepository.existsById(taskB.getId()));

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    @Test
    void userCannotLinkTaskToAnotherUsersApplication() {
        User userA = createUser("task-link-a@orbic.test");
        User userB = createUser("task-link-b@orbic.test");

        Job job = createTestJob();

        Application applicationB = new Application(
                job,
                ApplicationStatus.SAVED,
                null,
                "Private application"
        );

        applicationB.setUser(userB);
        applicationRepository.saveAndFlush(applicationB);

        try {
            authenticateAs(userA);

            ResponseStatusException exception = assertThrows(
                    ResponseStatusException.class,
                    () -> taskService.createTask(
                            new TaskRequest(
                                    "Unauthorized linked task",
                                    "Should not be created",
                                    LocalDate.now().plusDays(1),
                                    TaskPriority.MEDIUM,
                                    applicationB.getId()
                            )
                    )
            );

            assertEquals(400, exception.getStatusCode().value());

        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private Job createTestJob() {
        Job job = new Job(
                "Task Ownership Test Job",
                "Orbic Test Company",
                "Remote",
                JobType.FULL_TIME,
                "https://example.com/orbic/test/task-ownership",
                "Job created for task ownership testing",
                "TEST"
        );

        return jobRepository.saveAndFlush(job);
    }

    private User createUser(String email) {
        return userRepository.save(
                new User(email, "test-hash")
        );
    }

    private Task createTask(User user, String title) {
        Task task = new Task(
                title,
                "Ownership test",
                LocalDate.now().plusDays(3),
                TaskPriority.MEDIUM,
                null
        );

        task.setUser(user);

        return taskRepository.saveAndFlush(task);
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

    private void assertNotFound(Runnable action) {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                action::run
        );

        assertEquals(404, exception.getStatusCode().value());
    }
}
