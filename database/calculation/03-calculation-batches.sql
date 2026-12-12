CREATE TABLE IF NOT EXISTS calculation_schema.calculation_batches (
    id BIGSERIAL PRIMARY KEY,
    bank_id BIGINT NOT NULL,
    reporting_period DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    failure_reason TEXT,
    created_by BIGINT NOT NULL,
    correlation_id VARCHAR(128),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS calculation_schema.calculation_batch_modules (
    id BIGSERIAL PRIMARY KEY,
    batch_id BIGINT NOT NULL REFERENCES calculation_schema.calculation_batches(id),
    module_type VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL,
    blocker_reason TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_calculation_batch_module UNIQUE (batch_id, module_type)
);

CREATE INDEX IF NOT EXISTS idx_calculation_batch_bank_period
    ON calculation_schema.calculation_batches(bank_id, reporting_period, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_calculation_batch_modules_batch
    ON calculation_schema.calculation_batch_modules(batch_id, module_type);
