ALTER TABLE reconciliation_schema.investigation_cases
    ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;
