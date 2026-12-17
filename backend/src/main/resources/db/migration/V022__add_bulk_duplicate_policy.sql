ALTER TABLE bulk_jobs
    ADD COLUMN duplicate_policy VARCHAR(20) NOT NULL DEFAULT 'SKIP'
        CHECK (duplicate_policy IN ('SKIP','OVERWRITE','FAIL'));
