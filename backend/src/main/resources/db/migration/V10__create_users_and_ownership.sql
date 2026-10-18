
-- Create accounts.
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Ownership is nullable temporarily so existing records remain intact.
ALTER TABLE applications
    ADD COLUMN user_id BIGINT REFERENCES users(id);

ALTER TABLE tasks
    ADD COLUMN user_id BIGINT REFERENCES users(id);

-- Replace global application uniqueness with per-user uniqueness.
ALTER TABLE applications
    DROP CONSTRAINT applications_job_id_key;

ALTER TABLE applications
    ADD CONSTRAINT ux_applications_user_job
    UNIQUE (user_id, job_id);

CREATE INDEX idx_applications_user_id
    ON applications(user_id);

CREATE INDEX idx_tasks_user_id
    ON tasks(user_id);
