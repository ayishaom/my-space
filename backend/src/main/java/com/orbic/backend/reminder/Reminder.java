
package com.orbic.backend.reminder;

import com.orbic.backend.task.Task;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
    name = "reminders",
    uniqueConstraints = @UniqueConstraint(
        name = "ux_reminders_task_type",
        columnNames = {"task_id", "reminder_type"}
    )
)
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @Enumerated(EnumType.STRING)
    @Column(name = "reminder_type", nullable = false, length = 30)
    private ReminderType reminderType;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private boolean dismissed = false;

    @org.hibernate.annotations.CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Reminder() {
    }

    public Reminder(Task task, ReminderType reminderType, String message) {
        this.task = task;
        this.reminderType = reminderType;
        this.message = message;
    }

    public Long getId() {
        return id;
    }

    public Task getTask() {
        return task;
    }

    public ReminderType getReminderType() {
        return reminderType;
    }

    public String getMessage() {
        return message;
    }

    public boolean isDismissed() {
        return dismissed;
    }

    public void setDismissed(boolean dismissed) {
        this.dismissed = dismissed;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
