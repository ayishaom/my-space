
package com.orbic.backend.task;

import com.orbic.backend.application.ApplicationRepository;
import com.orbic.backend.auth.CurrentUserService;
import com.orbic.backend.auth.User;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TaskServiceTest {

    private TaskRepository taskRepository;
    private ApplicationRepository applicationRepository;
    private CurrentUserService currentUserService;
    private TaskService taskService;
    private User user;

    @BeforeEach
    void setUp() {
        taskRepository = mock(TaskRepository.class);
        applicationRepository = mock(ApplicationRepository.class);
        currentUserService = mock(CurrentUserService.class);
        user = mock(User.class);

        when(user.getId()).thenReturn(1L);
        when(currentUserService.requireCurrentUser())
                .thenReturn(user);

        taskService = new TaskService(
                taskRepository,
                applicationRepository,
                currentUserService
        );

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void blankTitleIsRejected() {
        TaskRequest request = new TaskRequest(
                "   ",
                "Description",
                null,
                TaskPriority.MEDIUM,
                null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.createTask(request)
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void nullTitleIsRejected() {
        TaskRequest request = new TaskRequest(
                null,
                "Description",
                null,
                TaskPriority.MEDIUM,
                null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.createTask(request)
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void titleLongerThan255CharactersIsRejected() {
        TaskRequest request = new TaskRequest(
                "A".repeat(256),
                null,
                null,
                TaskPriority.MEDIUM,
                null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.createTask(request)
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void validTitleIsTrimmedBeforeSaving() {
        TaskRequest request = new TaskRequest(
                "  Prepare interview  ",
                null,
                null,
                TaskPriority.HIGH,
                null
        );

        taskService.createTask(request);

        var captor = org.mockito.ArgumentCaptor.forClass(Task.class);

        verify(taskRepository).save(captor.capture());

        assertEquals(
                "Prepare interview",
                captor.getValue().getTitle()
        );
        assertSame(user, captor.getValue().getUser());
    }

    @Test
    void missingPriorityDefaultsToMedium() {
        TaskRequest request = new TaskRequest(
                "Review application",
                null,
                null,
                null,
                null
        );

        taskService.createTask(request);

        var captor = org.mockito.ArgumentCaptor.forClass(Task.class);

        verify(taskRepository).save(captor.capture());

        assertEquals(
                TaskPriority.MEDIUM,
                captor.getValue().getPriority()
        );
    }

    @Test
    void invalidApplicationIdReturnsBadRequest() {
        TaskRequest request = new TaskRequest(
                "Follow up",
                null,
                null,
                TaskPriority.MEDIUM,
                999L
        );

        when(applicationRepository.findByIdAndUser_Id(999L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.createTask(request)
        );

        assertEquals(400, exception.getStatusCode().value());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void missingTaskReturnsNotFound() {
        when(taskRepository.findByIdAndUser_Id(999L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.getTaskById(999L)
        );

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void partialUpdatePreservesUnchangedFields() {
        Task existingTask = new Task(
                "Original title",
                "Original description",
                LocalDate.of(2026, 12, 1),
                TaskPriority.LOW,
                null
        );

        existingTask.setUser(user);

        when(taskRepository.findByIdAndUser_Id(5L, 1L))
                .thenReturn(Optional.of(existingTask));

        TaskUpdateRequest request = new TaskUpdateRequest(
                "  Updated title  ",
                null,
                null,
                null,
                null
        );

        taskService.updateTask(5L, request);

        assertEquals("Updated title", existingTask.getTitle());
        assertEquals(
                "Original description",
                existingTask.getDescription()
        );
        assertEquals(
                LocalDate.of(2026, 12, 1),
                existingTask.getDueDate()
        );
        assertEquals(TaskPriority.LOW, existingTask.getPriority());
        assertFalse(existingTask.isCompleted());
    }
}
