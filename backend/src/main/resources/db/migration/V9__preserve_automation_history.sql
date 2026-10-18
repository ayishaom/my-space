ALTER TABLE automation_executions
    DROP CONSTRAINT fk_automation_task;

ALTER TABLE automation_executions
    ADD CONSTRAINT fk_automation_task
    FOREIGN KEY (task_id)
    REFERENCES tasks(id)
    ON DELETE SET NULL;

ALTER TABLE automation_executions
    ADD COLUMN task_title VARCHAR(255);

UPDATE automation_executions ae
SET task_title = t.title
FROM tasks t
WHERE ae.task_id = t.id;

ALTER TABLE automation_executions
    ALTER COLUMN task_title SET NOT NULL;