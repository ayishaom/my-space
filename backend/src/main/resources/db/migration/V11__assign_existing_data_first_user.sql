-- Assign legacy records only when exactly one user exists.
-- Fresh databases have no legacy records, so no user is required.

DO $$
DECLARE
    owner_id BIGINT;
BEGIN
    IF EXISTS (
        SELECT 1 FROM applications WHERE user_id IS NULL
    ) OR EXISTS (
        SELECT 1 FROM tasks WHERE user_id IS NULL
    ) THEN

        IF (SELECT COUNT(*) FROM users) <> 1 THEN
            RAISE EXCEPTION
                'Cannot assign legacy records: expected exactly one existing user';
        END IF;

        SELECT id INTO owner_id
        FROM users
        LIMIT 1;

        UPDATE applications
        SET user_id = owner_id
        WHERE user_id IS NULL;

        UPDATE tasks
        SET user_id = owner_id
        WHERE user_id IS NULL;
    END IF;
END $$;

-- All new records must have an owner.
ALTER TABLE applications
    ALTER COLUMN user_id SET NOT NULL;

ALTER TABLE tasks
    ALTER COLUMN user_id SET NOT NULL;