CREATE TABLE automation_executions (
    id BIGSERIAL PRIMARY KEY,
    application_id BIGINT NOT NULL,
    rule_key VARCHAR(100) NOT NULL,
    task_id BIGINT NOT NULL,
    executed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_automation_application
        FOREIGN KEY (application_id)
        REFERENCES applications(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_automation_task
        FOREIGN KEY (task_id)
        REFERENCES tasks(id)
        ON DELETE CASCADE,

    CONSTRAINT ux_automation_application_rule
        UNIQUE (application_id, rule_key)
);

CREATE INDEX idx_automation_executions_application
    ON automation_executions(application_id);