package com.orbic.backend.automation;

import com.orbic.backend.application.Application;
import com.orbic.backend.task.Task;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "automation_executions")
public class AutomationExecution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_key", nullable = false, length = 100)
    private AutomationRule ruleKey;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id")
    private Task task;

    @Column(name = "task_title", nullable = false)
    private String taskTitle;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "executed_at", nullable = false, updatable = false)
    private Instant executedAt;

    protected AutomationExecution() {
    }

    public AutomationExecution(
            Application application,
            AutomationRule ruleKey,
            Task task
    ) {
        this.application = application;
        this.ruleKey = ruleKey;
        this.task = task;
        this.taskTitle = task.getTitle();
    }

    public Long getId() {
        return id;
    }

    public Application getApplication() {
        return application;
    }

    public AutomationRule getRuleKey() {
        return ruleKey;
    }

    public Task getTask() {
        return task;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public Instant getExecutedAt() {
        return executedAt;
    }
}