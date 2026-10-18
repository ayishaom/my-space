package com.orbic.backend.automation;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    private final JdbcTemplate jdbcTemplate;

    public ActivityController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public List<ActivityResponse> getActivity() {
        return jdbcTemplate.query(
                """
                SELECT id, application_id, rule_key,
                       task_id, task_title, executed_at
                FROM automation_executions
                ORDER BY executed_at DESC, id DESC
                LIMIT 100
                """,
                (rs, rowNum) -> new ActivityResponse(
                        rs.getLong("id"),
                        rs.getLong("application_id"),
                        rs.getString("rule_key"),
                        rs.getObject("task_id", Long.class),
                        rs.getString("task_title"),
                        rs.getTimestamp("executed_at").toInstant()
                )
        );
    }
}