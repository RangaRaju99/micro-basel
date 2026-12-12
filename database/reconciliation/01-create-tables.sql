CREATE TABLE IF NOT EXISTS reconciliation_schema.data_quality_files (
    id BIGSERIAL PRIMARY KEY, bank_id BIGINT NOT NULL, original_file_name VARCHAR(255),
    storage_reference VARCHAR(500), checksum VARCHAR(64), status VARCHAR(30) NOT NULL DEFAULT 'UPLOADED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.validation_rules (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(200) NOT NULL,
    rule_definition TEXT NOT NULL, version INTEGER NOT NULL DEFAULT 1,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.validation_runs (
    id BIGSERIAL PRIMARY KEY, data_quality_file_id BIGINT NOT NULL REFERENCES reconciliation_schema.data_quality_files(id),
    rule_version VARCHAR(100), status VARCHAR(30) NOT NULL, started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMPTZ, failure_details TEXT
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.validation_results (
    id BIGSERIAL PRIMARY KEY, validation_run_id BIGINT NOT NULL REFERENCES reconciliation_schema.validation_runs(id),
    rule_id BIGINT NOT NULL REFERENCES reconciliation_schema.validation_rules(id),
    result_status VARCHAR(30) NOT NULL, message VARCHAR(1000), row_reference VARCHAR(200)
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.validation_issues (
    id BIGSERIAL PRIMARY KEY, validation_run_id BIGINT NOT NULL REFERENCES reconciliation_schema.validation_runs(id),
    issue_code VARCHAR(100) NOT NULL, description TEXT, status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    assigned_user_id BIGINT, resolved_at TIMESTAMPTZ, resolution_note TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.reconciliation_runs (
    id BIGSERIAL PRIMARY KEY, bank_id BIGINT NOT NULL, reporting_period DATE NOT NULL,
    status VARCHAR(30) NOT NULL, started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ended_at TIMESTAMPTZ, source_reference VARCHAR(255), version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.reconciliation_results (
    id BIGSERIAL PRIMARY KEY, reconciliation_run_id BIGINT NOT NULL REFERENCES reconciliation_schema.reconciliation_runs(id),
    item_code VARCHAR(100) NOT NULL, expected_value NUMERIC(38,12), actual_value NUMERIC(38,12),
    variance NUMERIC(38,12), status VARCHAR(30) NOT NULL
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.variance_analysis (
    id BIGSERIAL PRIMARY KEY, reconciliation_run_id BIGINT NOT NULL REFERENCES reconciliation_schema.reconciliation_runs(id),
    analysis_reference VARCHAR(255), variance_amount NUMERIC(38,12), explanation TEXT,
    status VARCHAR(30) NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.exception_categories (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(200) NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.root_cause_categories (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(200) NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.business_exception_records (
    id BIGSERIAL PRIMARY KEY, category_id BIGINT NOT NULL REFERENCES reconciliation_schema.exception_categories(id),
    root_cause_id BIGINT REFERENCES reconciliation_schema.root_cause_categories(id),
    bank_id BIGINT NOT NULL, description TEXT NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.investigation_cases (
    id BIGSERIAL PRIMARY KEY, exception_id BIGINT NOT NULL REFERENCES reconciliation_schema.business_exception_records(id),
    assigned_user_id BIGINT, status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, completed_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.investigation_findings (
    id BIGSERIAL PRIMARY KEY, investigation_id BIGINT NOT NULL REFERENCES reconciliation_schema.investigation_cases(id),
    finding TEXT NOT NULL, actor_user_id BIGINT, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.approval_cases (
    id BIGSERIAL PRIMARY KEY, investigation_id BIGINT NOT NULL REFERENCES reconciliation_schema.investigation_cases(id),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', actor_user_id BIGINT,
    remarks VARCHAR(1000), decided_at TIMESTAMPTZ, version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.reconciliation_records (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, status VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE IF NOT EXISTS reconciliation_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);
