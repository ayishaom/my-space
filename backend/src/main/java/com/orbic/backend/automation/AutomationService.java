
package com.orbic.backend.automation;

import com.orbic.backend.application.Application;
import com.orbic.backend.application.ApplicationStatus;
import com.orbic.backend.task.Task;
import com.orbic.backend.task.TaskPriority;
import com.orbic.backend.task.TaskRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class AutomationService {

    private final TaskRepository taskRepository;
    private final JdbcTemplate jdbcTemplate;

    public AutomationService(
            TaskRepository taskRepository,
            JdbcTemplate jdbcTemplate
    ) {
        this.taskRepository = taskRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public void onApplicationCreated(Application application) {
        applyRule(application, application.getStatus());
    }

    @Transactional
    public void onApplicationStatusChanged(
            Application application,
            ApplicationStatus previousStatus
    ) {
        if (previousStatus == application.getStatus()) {
            return;
        }

        applyRule(application, application.getStatus());
    }

    private void applyRule(
            Application application,
            ApplicationStatus status
    ) {
        if (status == null) {
            return;
        }

        AutomationRule rule;
        String title;
        String description;
        LocalDate dueDate;
        TaskPriority priority;

        switch (status) {
            case SAVED -> {
                rule = AutomationRule.APPLICATION_SAVED_REVIEW;
                title = "Review job: " + application.getJob().getTitle();
                description = "Review the requirements and prepare an application.";
                dueDate = LocalDate.now().plusDays(1);
                priority = TaskPriority.MEDIUM;
            }

            case APPLIED -> {
                rule = AutomationRule.APPLICATION_APPLIED_FOLLOWUP;
                title = "Follow up: " + application.getJob().getTitle();
                description = "Check the application status and consider following up.";
                dueDate = LocalDate.now().plusDays(7);
                priority = TaskPriority.MEDIUM;
            }

            case INTERVIEW -> {
                rule = AutomationRule.APPLICATION_INTERVIEW_PREP;
                title = "Prepare for interview: " + application.getJob().getTitle();
                description = "Research the company and practice interview questions.";
                dueDate = LocalDate.now().plusDays(2);
                priority = TaskPriority.HIGH;
            }

            default -> {
                return;
            }
        }

        // Reserve the unique rule before creating its task.
        // If this application/rule already exists, do nothing.
        int reserved = jdbcTemplate.update(
                """
                INSERT INTO automation_executions
                    (application_id, rule_key, task_id, task_title)
                VALUES (?, ?, NULL, ?)
                ON CONFLICT (application_id, rule_key)
                DO NOTHING
                """,
                application.getId(),
                rule.name(),
                title
        );

        if (reserved == 0) {
            return;
        }

        // Create the task associated with this application.
        Task task = new Task(
                title,
                description,
                dueDate,
                priority,
                application
        );

        // Automated tasks inherit their application's owner.
        task.setUser(application.getUser());

        Task savedTask = taskRepository.save(task);

        // Link the automation history record to the new task.
        jdbcTemplate.update(
                """
                UPDATE automation_executions
                SET task_id = ?
                WHERE application_id = ?
                  AND rule_key = ?
                """,
                savedTask.getId(),
                application.getId(),
                rule.name()
        );
    }
}
