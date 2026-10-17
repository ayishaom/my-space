package com.orbic.backend.automation;

import com.orbic.backend.application.Application;
import com.orbic.backend.application.ApplicationStatus;
import com.orbic.backend.job.Job;
import com.orbic.backend.task.Task;
import com.orbic.backend.task.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.concurrent.atomic.AtomicLong;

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
        automationService = new AutomationService(taskRepository, jdbcTemplate);
    }

    @Test
    void appliedStatusCreatesFollowUpTask() {
        Application application = mockApplication(ApplicationStatus.APPLIED);

        when(jdbcTemplate.update(anyString(), any(Object[].class)))
                .thenReturn(1);

        AtomicLong nextId = new AtomicLong(100L);

        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            // The service needs a generated task ID; this test focuses
            // on the task's contents rather than JPA ID generation.
            return task;
        });

        automationService.onApplicationCreated(application);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());

        Task task = captor.getValue();

        assertTrue(task.getTitle().startsWith("Follow up:"));
        assertEquals(com.orbic.backend.task.TaskPriority.MEDIUM, task.getPriority());
        assertEquals(java.time.LocalDate.now().plusDays(7), task.getDueDate());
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

        when(jdbcTemplate.update(anyString(), any(Object[].class)))
                .thenReturn(1);

        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        automationService.onApplicationCreated(application);

        ArgumentCaptor<Task> captor = ArgumentCaptor.forClass(Task.class);
        verify(taskRepository).save(captor.capture());

        Task task = captor.getValue();

        assertTrue(task.getTitle().startsWith("Prepare for interview:"));
        assertEquals(com.orbic.backend.task.TaskPriority.HIGH, task.getPriority());
        assertEquals(java.time.LocalDate.now().plusDays(2), task.getDueDate());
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