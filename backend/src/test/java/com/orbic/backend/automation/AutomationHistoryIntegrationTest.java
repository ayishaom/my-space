package com.orbic.backend.automation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AutomationHistoryIntegrationTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void deletingGeneratedTaskPreservesAutomationHistory() {

        // Create an independent test user.
        Long userId = jdbcTemplate.queryForObject(
                """
                INSERT INTO users (email, password_hash)
                VALUES (?, ?)
                RETURNING id
                """,
                Long.class,
                "automation-history-test@orbic.local",
                "test-password-hash"
        );

        assertNotNull(userId);

        // Create an independent test job.
        Long jobId = jdbcTemplate.queryForObject(
                """
                INSERT INTO jobs
                    (title, company, location, type, url, source)
                VALUES
                    (?, ?, ?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                "Automation History Test Job",
                "Orbic Test Company",
                "Remote",
                "FULL_TIME",
                "https://example.com/orbic/automation-history-test",
                "TEST"
        );

        assertNotNull(jobId);

        // Create an application belonging to the test user.
        Long applicationId = jdbcTemplate.queryForObject(
                """
                INSERT INTO applications (job_id, status, user_id)
                VALUES (?, ?, ?)
                RETURNING id
                """,
                Long.class,
                jobId,
                "SAVED",
                userId
        );

        assertNotNull(applicationId);

        // Create a generated task owned by the same user.
        Long taskId = jdbcTemplate.queryForObject(
                """
                INSERT INTO tasks
                    (title, description, due_date, priority,
                     completed, application_id, user_id, created_at)
                VALUES
                    (?, ?, CURRENT_DATE, ?, false, ?, ?, NOW())
                RETURNING id
                """,
                Long.class,
                "History regression task",
                "Verify preserved automation history",
                "MEDIUM",
                applicationId,
                userId
        );

        assertNotNull(taskId);

        // Record the automation execution.
        Long executionId = jdbcTemplate.queryForObject(
                """
                INSERT INTO automation_executions
                    (application_id, rule_key, task_id, task_title)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """,
                Long.class,
                applicationId,
                "HISTORY_REGRESSION_TEST",
                taskId,
                "History regression task"
        );

        assertNotNull(executionId);

        // Delete the generated task.
        jdbcTemplate.update(
                "DELETE FROM tasks WHERE id = ?",
                taskId
        );

        // The automation execution must still exist.
        Integer executionCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM automation_executions
                WHERE id = ?
                """,
                Integer.class,
                executionId
        );

        assertEquals(1, executionCount);

        // The deleted task reference must be null.
        Long remainingTaskId = jdbcTemplate.queryForObject(
                """
                SELECT task_id
                FROM automation_executions
                WHERE id = ?
                """,
                Long.class,
                executionId
        );

        assertNull(remainingTaskId);

        // The original task title must still be available.
        String preservedTitle = jdbcTemplate.queryForObject(
                """
                SELECT task_title
                FROM automation_executions
                WHERE id = ?
                """,
                String.class,
                executionId
        );

        assertEquals(
                "History regression task",
                preservedTitle
        );
    }
}