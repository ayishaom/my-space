CREATE TABLE tasks (
    id BIGSERIAL PRIMARY KEY,

    title VARCHAR(255) NOT NULL,

    description TEXT,

    due_date DATE,

    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',

    completed BOOLEAN NOT NULL DEFAULT FALSE,

    application_id BIGINT,

    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

        CONSTRAINT fk_tasks_application
        FOREIGN KEY (application_id)
        REFERENCES applications(id)
        ON DELETE SET NULL,

    CONSTRAINT chk_tasks_priority
        CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH'))


);

CREATE INDEX idx_tasks_due_date
    ON tasks(due_date);

CREATE INDEX idx_tasks_application_id
    ON tasks(application_id)