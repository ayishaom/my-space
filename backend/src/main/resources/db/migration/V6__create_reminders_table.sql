
CREATE TABLE reminders (
    id BIGSERIAL PRIMARY KEY,

    task_id BIGINT NOT NULL,

    reminder_type VARCHAR(30) NOT NULL,

    message VARCHAR(500) NOT NULL,

    dismissed BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_reminders_task
        FOREIGN KEY (task_id)
        REFERENCES tasks(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_reminders_type
        CHECK (reminder_type IN ('UPCOMING', 'DUE_TODAY', 'OVERDUE')),

    CONSTRAINT ux_reminders_task_type
        UNIQUE (task_id, reminder_type)
);

CREATE INDEX idx_reminders_dismissed
    ON reminders(dismissed);
