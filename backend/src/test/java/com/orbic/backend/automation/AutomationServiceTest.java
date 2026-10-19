
package com.orbic.backend.automation;

import com.orbic.backend.application.Application;
import com.orbic.backend.application.ApplicationStatus;
import com.orbic.backend.auth.User;
import com.orbic.backend.job.Job;
import com.orbic.backend.task.Task;
import com.orbic.backend.task.TaskPriority;
import com.orbic.backend.task.TaskRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AutomationServiceTest {

    private TaskRepository taskRepository;
    private JdbcTemplate jdbcTemplate;
    private AutomationService automationService;

    @BeforeEach
    void setUp() {
        taskRepository = mock(TaskRepository.class);
        jdbcTemplate = mock(JdbcTemplate.class);

        automationService = new AutomationService(
                taskRepository,
                jdbcTemplate
        );
    }

    @Test
    void appliedStatusCreatesFollowUpTask() {
        Application application = mockApplication(ApplicationStatus.APPLIED);

        allowRuleReservation();

        automationService.onApplicationCreated(application);

        Task task = captureSavedTask();

        assertTrue(task.getTitle().startsWith("Follow up:"));
        assertEquals(TaskPriority.MEDIUM, task.getPriority());
        assertEquals(LocalDate.now().plusDays(7), task.getDueDate());
    }

    @Test
    void unchangedStatusDoesNotCreateTask() {
        Application application = mockApplication(ApplicationStatus.APPLIED);

        automationService.onApplicationStatusChanged(
                application,
                ApplicationStatus.APPLIED
        );

        verifyNoInteractions(taskRepository, jdbcTemplate);
    }

    @Test
    void existingRuleDoesNotCreateDuplicateTask() {
        Application application = mockApplication(ApplicationStatus.APPLIED);

        when(jdbcTemplate.update(anyString(), any(Object[].class)))
                .thenReturn(0);

        automationService.onApplicationCreated(application);

        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void interviewStatusCreatesHighPriorityTask() {
        Application application = mockApplication(ApplicationStatus.INTERVIEW);

        allowRuleReservation();

        automationService.onApplicationCreated(application);

        Task task = captureSavedTask();

        assertTrue(
                task.getTitle().startsWith("Prepare for interview:")
        );
        assertEquals(TaskPriority.HIGH, task.getPriority());
        assertEquals(LocalDate.now().plusDays(2), task.getDueDate());
    }

    @Test
    void savedStatusCreatesReviewTask() {
        Application application = mockApplication(ApplicationStatus.SAVED);

        allowRuleReservation();

        automationService.onApplicationCreated(application);

        Task task = captureSavedTask();

        assertTrue(task.getTitle().startsWith("Review job:"));
        assertEquals(TaskPriority.MEDIUM, task.getPriority());
        assertEquals(LocalDate.now().plusDays(1), task.getDueDate());
    }

    @Test
    void generatedTaskInheritsApplicationOwner() {
        Application application = mockApplication(ApplicationStatus.APPLIED);
        User owner = mock(User.class);

        when(application.getUser()).thenReturn(owner);

        allowRuleReservation();

        automationService.onApplicationCreated(application);

        Task task = captureSavedTask();

        assertSame(owner, task.getUser());
    }

    @Test
    void nullStatusDoesNotCreateTask() {
        Application application = mockApplication(null);

        automationService.onApplicationCreated(application);

        verifyNoInteractions(taskRepository, jdbcTemplate);
    }

    @Test
    void taskSaveFailureIsPropagated() {
        Application application = mockApplication(ApplicationStatus.APPLIED);

        when(jdbcTemplate.update(anyString(), any(Object[].class)))
                .thenReturn(1);

        when(taskRepository.save(any(Task.class)))
                .thenThrow(new IllegalStateException("Task save failed"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> automationService.onApplicationCreated(application)
        );

        assertEquals("Task save failed", exception.getMessage());

        verify(taskRepository).save(any(Task.class));
    }

    private void allowRuleReservation() {
        when(jdbcTemplate.update(anyString(), any(Object[].class)))
                .thenReturn(1);

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Task captureSavedTask() {
        ArgumentCaptor<Task> captor =
                ArgumentCaptor.forClass(Task.class);

        verify(taskRepository).save(captor.capture());

        return captor.getValue();
    }

    private Application mockApplication(ApplicationStatus status) {
        Application application = mock(Application.class);
        Job job = mock(Job.class);

        when(application.getId()).thenReturn(2L);
        when(application.getStatus()).thenReturn(status);
        when(application.getJob()).thenReturn(job);
        when(job.getTitle()).thenReturn("Software Developer");

        return application;
    }
}
