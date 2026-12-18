ALTER TABLE calculation_schema.calculation_history
    ADD COLUMN IF NOT EXISTS previous_status VARCHAR(30);

ALTER TABLE calculation_schema.calculation_history
    ADD COLUMN IF NOT EXISTS new_status VARCHAR(30);

ALTER TABLE calculation_schema.calculation_history
    ADD COLUMN IF NOT EXISTS correlation_id VARCHAR(128);
