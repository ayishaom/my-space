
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

        // Use existing database records created by the test setup.
        // This test verifies the foreign key behavior introduced in V9.

        Long applicationId = jdbcTemplate.queryForObject(
                "SELECT id FROM applications ORDER BY id LIMIT 1",
                Long.class
        );

        assertNotNull(applicationId);

        // Create a task associated with an existing application.
        Long taskId = jdbcTemplate.queryForObject(
                """
                INSERT INTO tasks
                    (title, description, due_date, priority,
                     completed, application_id, created_at)
                VALUES
                    ('History regression task',
                     'Verify preserved automation history',
                     CURRENT_DATE,
                     'MEDIUM',
                     false,
                     ?,
                     NOW())
                RETURNING id
                """,
                Long.class,
                applicationId
        );

        assertNotNull(taskId);

        Long executionId = jdbcTemplate.queryForObject(
                """
                INSERT INTO automation_executions
                    (application_id, rule_key, task_id, task_title)
                VALUES
                    (?, 'HISTORY_REGRESSION_TEST', ?,
                     'History regression task')
                RETURNING id
                """,
                Long.class,
                applicationId,
                taskId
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
