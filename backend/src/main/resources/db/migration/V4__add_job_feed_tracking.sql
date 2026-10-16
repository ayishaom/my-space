-- Track whether imported job listings are still active.
-- Existing jobs remain active by default.

ALTER TABLE jobs
   ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;

-- Store a provider-specific identifier for imported jobs.
-- Existing jobs can leave this NULL.

ALTER TABLE jobs 
   ADD COLUMN external_id VARCHAR(255);


-- Prevent duplicate records from the same provider.

CREATE UNIQUE INDEX ux_jobs_source_external_id
    ON jobs (source, external_id)
    WHERE external_id IS NOT NULL;

-- Store the latest successfully processed feed cursor.

CREATE TABLE feed_sync_state(
    id BIGSERIAL PRIMARY KEY,
    source VARCHAR(100) NOT NULL UNIQUE,
    cursor_value TEXT,
    last_synced_at TIMESTAMP WITH TIME ZONE
);

