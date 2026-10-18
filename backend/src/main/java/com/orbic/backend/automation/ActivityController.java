
package com.orbic.backend.automation;

import com.orbic.backend.auth.CurrentUserService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    private final JdbcTemplate jdbcTemplate;
    private final CurrentUserService currentUserService;

    public ActivityController(
            JdbcTemplate jdbcTemplate,
            CurrentUserService currentUserService
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<ActivityResponse> getActivity() {
        Long userId = currentUserService.requireCurrentUser().getId();

        return jdbcTemplate.query(
                """
                SELECT ae.id, ae.application_id, ae.rule_key,
                       ae.task_id, ae.task_title, ae.executed_at
                FROM automation_executions ae
                JOIN applications a
                    ON a.id = ae.application_id
                WHERE a.user_id = ?
                ORDER BY ae.executed_at DESC, ae.id DESC
                LIMIT 100
                """,
                (rs, rowNum) -> new ActivityResponse(
                        rs.getLong("id"),
                        rs.getLong("application_id"),
                        rs.getString("rule_key"),
                        rs.getObject("task_id", Long.class),
                        rs.getString("task_title"),
                        rs.getTimestamp("executed_at").toInstant()
                ),
                userId
        );
    }
}
