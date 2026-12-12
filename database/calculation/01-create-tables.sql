CREATE TABLE IF NOT EXISTS calculation_schema.calculation_runs (
    id BIGSERIAL PRIMARY KEY, bank_id BIGINT NOT NULL, reporting_period DATE NOT NULL,
    calculation_type VARCHAR(50) NOT NULL, execution_mode VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL, input_reference VARCHAR(255), rule_version VARCHAR(100),
    started_at TIMESTAMPTZ, ended_at TIMESTAMPTZ, failure_details TEXT,
    retry_count INTEGER NOT NULL DEFAULT 0, version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS calculation_schema.calculation_results (
    id BIGSERIAL PRIMARY KEY, calculation_run_id BIGINT NOT NULL REFERENCES calculation_schema.calculation_runs(id),
    result_type VARCHAR(50) NOT NULL, result_value NUMERIC(38,12), result_summary TEXT,
    approved BOOLEAN NOT NULL DEFAULT FALSE, locked BOOLEAN NOT NULL DEFAULT FALSE,
    version BIGINT NOT NULL DEFAULT 0, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS calculation_schema.rwa_results (
    id BIGSERIAL PRIMARY KEY, calculation_run_id BIGINT NOT NULL REFERENCES calculation_schema.calculation_runs(id),
    exposure_amount NUMERIC(38,12), risk_weighted_assets NUMERIC(38,12), version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS calculation_schema.capital_results (
    id BIGSERIAL PRIMARY KEY, calculation_run_id BIGINT NOT NULL REFERENCES calculation_schema.calculation_runs(id),
    tier1_capital NUMERIC(38,12), total_capital NUMERIC(38,12), capital_ratio NUMERIC(20,8),
    version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS calculation_schema.liquidity_results (
    id BIGSERIAL PRIMARY KEY, calculation_run_id BIGINT NOT NULL REFERENCES calculation_schema.calculation_runs(id),
    liquidity_value NUMERIC(38,12), liquidity_ratio NUMERIC(20,8), version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS calculation_schema.leverage_results (
    id BIGSERIAL PRIMARY KEY, calculation_run_id BIGINT NOT NULL REFERENCES calculation_schema.calculation_runs(id),
    leverage_exposure NUMERIC(38,12), leverage_ratio NUMERIC(20,8), version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS calculation_schema.calculation_history (
    id BIGSERIAL PRIMARY KEY, calculation_run_id BIGINT NOT NULL REFERENCES calculation_schema.calculation_runs(id),
    action VARCHAR(100) NOT NULL, actor_user_id BIGINT, details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS calculation_schema.calculation_approvals (
    id BIGSERIAL PRIMARY KEY, calculation_run_id BIGINT NOT NULL REFERENCES calculation_schema.calculation_runs(id),
    status VARCHAR(30) NOT NULL, actor_user_id BIGINT, reason VARCHAR(1000),
    decided_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS calculation_schema.calculation_snapshots (
    id BIGSERIAL PRIMARY KEY, calculation_run_id BIGINT NOT NULL REFERENCES calculation_schema.calculation_runs(id),
    snapshot_reference VARCHAR(255) NOT NULL, content_hash VARCHAR(64) NOT NULL,
    created_by BIGINT, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS calculation_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);
