-- BaselTrack remote initialization for PostgreSQL SQL clients such as Eclipse SQL Scrapbook.
-- Execute this complete file as one script on a newly created, authorized database.
-- The explicit transaction ensures a PostgreSQL statement error cannot leave partial committed DDL.
-- Stop on the first reported error; rollback the open transaction before retrying.
-- PostgreSQL roles and grants are intentionally separate DBA operations.
-- The Reporting workflow schema and indexes are in reporting/01-create-tables.sql and reporting/02-create-indexes.sql.

BEGIN;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM pg_namespace
        WHERE nspname IN (
            'identity_schema', 'configuration_schema', 'ingestion_schema',
            'calculation_schema', 'reconciliation_schema', 'reporting_schema',
            'notification_schema'
        )
    ) THEN
        RAISE EXCEPTION
            'BaselTrack schemas already exist; this baseline initializer is one-time only';
    END IF;
END
$$;

-- Source: 01-create-schemas.sql
CREATE SCHEMA IF NOT EXISTS identity_schema;
CREATE SCHEMA IF NOT EXISTS configuration_schema;
CREATE SCHEMA IF NOT EXISTS ingestion_schema;
CREATE SCHEMA IF NOT EXISTS calculation_schema;
CREATE SCHEMA IF NOT EXISTS reconciliation_schema;
CREATE SCHEMA IF NOT EXISTS reporting_schema;
CREATE SCHEMA IF NOT EXISTS notification_schema;

-- Source: identity/01-create-tables.sql
CREATE TABLE IF NOT EXISTS identity_schema.users (
    id BIGSERIAL PRIMARY KEY, username VARCHAR(100) NOT NULL UNIQUE, email VARCHAR(255) NOT NULL UNIQUE,
    first_name VARCHAR(100), last_name VARCHAR(100), mobile_number VARCHAR(30),
    password_hash VARCHAR(255) NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    failed_login_attempts INTEGER NOT NULL DEFAULT 0, account_locked BOOLEAN NOT NULL DEFAULT FALSE,
    password_changed_at TIMESTAMPTZ, password_expires_at TIMESTAMPTZ,
    last_login_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_user_status CHECK (status IN ('ACTIVE','INACTIVE','LOCKED','DISABLED'))
);
CREATE TABLE IF NOT EXISTS identity_schema.roles (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(100) NOT NULL UNIQUE, description VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.permissions (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(150) NOT NULL,
    description VARCHAR(500), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS identity_schema.role_permissions (
    role_id BIGINT NOT NULL REFERENCES identity_schema.roles(id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES identity_schema.permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);
CREATE TABLE IF NOT EXISTS identity_schema.user_roles (
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES identity_schema.roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);
CREATE TABLE IF NOT EXISTS identity_schema.banks (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(30) NOT NULL UNIQUE, name VARCHAR(255) NOT NULL,
    country VARCHAR(100), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_bank_status CHECK (status IN ('ACTIVE','INACTIVE'))
);
CREATE TABLE IF NOT EXISTS identity_schema.user_bank_access (
    id BIGSERIAL PRIMARY KEY, user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    bank_id BIGINT NOT NULL REFERENCES identity_schema.banks(id) ON DELETE CASCADE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', granted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, bank_id)
);
CREATE TABLE IF NOT EXISTS identity_schema.user_sessions (
    id BIGSERIAL PRIMARY KEY, session_id UUID NOT NULL UNIQUE, user_id BIGINT NOT NULL REFERENCES identity_schema.users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, expires_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', logout_at TIMESTAMPTZ, revoked_at TIMESTAMPTZ,
    refresh_token_hash VARCHAR(64), metadata TEXT,
    CONSTRAINT chk_session_status CHECK (status IN ('ACTIVE','EXPIRED','REVOKED','LOGGED_OUT'))
);
CREATE TABLE IF NOT EXISTS identity_schema.refresh_tokens (
    id BIGSERIAL PRIMARY KEY, token_hash VARCHAR(64) NOT NULL UNIQUE,
    session_id UUID NOT NULL REFERENCES identity_schema.user_sessions(session_id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id), expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ, replaced_by_hash VARCHAR(64), created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.password_policies (
    id BIGSERIAL PRIMARY KEY, minimum_length INTEGER NOT NULL DEFAULT 12,
    maximum_length INTEGER NOT NULL DEFAULT 128, expiry_days INTEGER NOT NULL DEFAULT 90,
    lockout_attempts INTEGER NOT NULL DEFAULT 5, require_uppercase BOOLEAN NOT NULL DEFAULT TRUE,
    require_lowercase BOOLEAN NOT NULL DEFAULT TRUE, require_digit BOOLEAN NOT NULL DEFAULT TRUE,
    require_special BOOLEAN NOT NULL DEFAULT TRUE, history_count INTEGER NOT NULL DEFAULT 5,
    CONSTRAINT chk_password_policy CHECK (minimum_length > 0 AND maximum_length >= minimum_length)
);
CREATE TABLE IF NOT EXISTS identity_schema.password_history (
    id BIGSERIAL PRIMARY KEY, user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    password_hash VARCHAR(255) NOT NULL, changed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.password_reset_tokens (
    id BIGSERIAL PRIMARY KEY, token_hash VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL, consumed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.user_access_codes (
    id BIGSERIAL PRIMARY KEY, batch_id UUID NOT NULL,
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    code_hash VARCHAR(60) NOT NULL, purpose VARCHAR(30) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL, used_at TIMESTAMPTZ,
    failed_attempts INTEGER NOT NULL DEFAULT 0, revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT REFERENCES identity_schema.users(id) ON DELETE SET NULL,
    CONSTRAINT chk_user_access_code_purpose CHECK (purpose IN ('LOGIN','PASSWORD_RESET')),
    CONSTRAINT chk_user_access_code_failed_attempts CHECK (failed_attempts >= 0)
);
CREATE TABLE IF NOT EXISTS identity_schema.otp_attempt_rate_limits (
    subject_hash VARCHAR(64) NOT NULL,
    purpose VARCHAR(30) NOT NULL,
    window_started_at TIMESTAMPTZ NOT NULL,
    request_count INTEGER NOT NULL,
    PRIMARY KEY (subject_hash, purpose),
    CONSTRAINT chk_otp_rate_limit_purpose CHECK (purpose IN ('LOGIN','PASSWORD_RESET')),
    CONSTRAINT chk_otp_rate_limit_request_count CHECK (request_count > 0)
);
CREATE TABLE IF NOT EXISTS identity_schema.user_profiles (
    id BIGSERIAL PRIMARY KEY, user_id BIGINT NOT NULL UNIQUE REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    display_name VARCHAR(200), timezone VARCHAR(100), locale VARCHAR(20), updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.identity_records (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, status VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE IF NOT EXISTS identity_schema.logins (
    id BIGSERIAL PRIMARY KEY
);
CREATE TABLE IF NOT EXISTS identity_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);

-- Source: configuration/01-create-tables.sql
CREATE TABLE IF NOT EXISTS configuration_schema.code_masters (
    id BIGSERIAL PRIMARY KEY, code_type VARCHAR(100) NOT NULL, code_value VARCHAR(100) NOT NULL,
    description VARCHAR(500), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(code_type, code_value)
);
CREATE TABLE IF NOT EXISTS configuration_schema.module_masters (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(200) NOT NULL,
    description VARCHAR(500), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS configuration_schema.system_configurations (
    id BIGSERIAL PRIMARY KEY, config_key VARCHAR(200) NOT NULL UNIQUE, config_value TEXT NOT NULL,
    module_id BIGINT REFERENCES configuration_schema.module_masters(id),
    description VARCHAR(500), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS configuration_schema.configuration_history (
    id BIGSERIAL PRIMARY KEY, configuration_id BIGINT NOT NULL REFERENCES configuration_schema.system_configurations(id),
    old_value TEXT, new_value TEXT, changed_by VARCHAR(100) NOT NULL,
    changed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS configuration_schema.audit_trails (
    id BIGSERIAL PRIMARY KEY, event_id UUID NOT NULL UNIQUE, actor_user_id BIGINT,
    bank_id BIGINT, module VARCHAR(100) NOT NULL, action VARCHAR(100) NOT NULL,
    entity_name VARCHAR(150) NOT NULL, entity_id VARCHAR(150) NOT NULL,
    old_value TEXT, new_value TEXT, trace_id VARCHAR(128), created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS configuration_schema.configuration_records (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, status VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE IF NOT EXISTS configuration_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);

-- Source: ingestion/01-create-tables.sql
CREATE TABLE IF NOT EXISTS ingestion_schema.source_systems (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(200) NOT NULL,
    description VARCHAR(1000), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS ingestion_schema.data_feeds (
    id BIGSERIAL PRIMARY KEY, source_system_id BIGINT NOT NULL REFERENCES ingestion_schema.source_systems(id),
    code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(200) NOT NULL, feed_type VARCHAR(100),
    format VARCHAR(50), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS ingestion_schema.ingestion_schedules (
    id BIGSERIAL PRIMARY KEY, data_feed_id BIGINT NOT NULL REFERENCES ingestion_schema.data_feeds(id),
    cron_expression VARCHAR(100) NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    last_run_at TIMESTAMPTZ, next_run_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS ingestion_schema.ingestion_schedule_runs (
    id BIGSERIAL PRIMARY KEY, schedule_id BIGINT NOT NULL REFERENCES ingestion_schema.ingestion_schedules(id),
    started_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, ended_at TIMESTAMPTZ,
    status VARCHAR(30) NOT NULL, summary TEXT, failure_details TEXT
);
CREATE TABLE IF NOT EXISTS ingestion_schema.data_submissions (
    id BIGSERIAL PRIMARY KEY, bank_id BIGINT NOT NULL, data_feed_id BIGINT NOT NULL REFERENCES ingestion_schema.data_feeds(id),
    reporting_period DATE NOT NULL, original_file_name VARCHAR(255), storage_reference VARCHAR(500),
    file_size BIGINT, content_type VARCHAR(150), checksum VARCHAR(64),
    submission_status VARCHAR(30) NOT NULL DEFAULT 'RECEIVED', processing_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    validation_status VARCHAR(30) NOT NULL DEFAULT 'PENDING', malware_scan_status VARCHAR(30) NOT NULL DEFAULT 'UNVERIFIED',
    record_count INTEGER, retry_count INTEGER NOT NULL DEFAULT 0, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS ingestion_schema.submission_errors (
    id BIGSERIAL PRIMARY KEY, submission_id BIGINT NOT NULL REFERENCES ingestion_schema.data_submissions(id) ON DELETE CASCADE,
    row_number INTEGER, field_name VARCHAR(150), error_code VARCHAR(100) NOT NULL,
    message VARCHAR(1000) NOT NULL, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS ingestion_schema.ingestion_records (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, status VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE IF NOT EXISTS ingestion_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);

-- Source: reconciliation/01-create-tables.sql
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

-- Source: calculation/01-create-tables.sql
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

-- Source: reporting/01-create-tables.sql
CREATE TABLE IF NOT EXISTS reporting_schema.report_requests (
    id BIGSERIAL PRIMARY KEY, report_type VARCHAR(100) NOT NULL, report_name VARCHAR(200) NOT NULL,
    reporting_period DATE NOT NULL, bank_id BIGINT NOT NULL, priority VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    remarks TEXT, status VARCHAR(30) NOT NULL DEFAULT 'PENDING', cancellation_reason VARCHAR(1000),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reporting_schema.report_templates (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(200) NOT NULL,
    report_type VARCHAR(100) NOT NULL, description VARCHAR(1000), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reporting_schema.report_template_versions (
    id BIGSERIAL PRIMARY KEY, template_id BIGINT NOT NULL REFERENCES reporting_schema.report_templates(id),
    version INTEGER NOT NULL, content_reference VARCHAR(500), status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, UNIQUE(template_id, version)
);
CREATE TABLE IF NOT EXISTS reporting_schema.regulatory_reports (
    id BIGSERIAL PRIMARY KEY, report_request_id BIGINT REFERENCES reporting_schema.report_requests(id),
    template_version_id BIGINT NOT NULL REFERENCES reporting_schema.report_template_versions(id),
    calculation_result_id BIGINT, bank_id BIGINT NOT NULL, reporting_period DATE NOT NULL,
    generation_status VARCHAR(30) NOT NULL DEFAULT 'PENDING', approval_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    submission_status VARCHAR(30) NOT NULL DEFAULT 'NOT_SUBMITTED', report_version INTEGER NOT NULL DEFAULT 1,
    file_reference VARCHAR(500), archived BOOLEAN NOT NULL DEFAULT FALSE,
    created_by_user_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reporting_schema.supporting_documents (
    id BIGSERIAL PRIMARY KEY, report_id BIGINT NOT NULL REFERENCES reporting_schema.regulatory_reports(id),
    original_file_name VARCHAR(255) NOT NULL, storage_reference VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL, content_type VARCHAR(150), checksum VARCHAR(64),
    uploaded_user_id BIGINT NOT NULL, verification_status VARCHAR(30) NOT NULL DEFAULT 'UNVERIFIED',
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reporting_schema.workflow_instances (
    id BIGSERIAL PRIMARY KEY, report_id BIGINT NOT NULL REFERENCES reporting_schema.regulatory_reports(id),
    report_version INTEGER NOT NULL DEFAULT 1, created_by_user_id BIGINT,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMPTZ
);
CREATE TABLE IF NOT EXISTS reporting_schema.workflow_stages (
    id BIGSERIAL PRIMARY KEY, workflow_id BIGINT NOT NULL REFERENCES reporting_schema.workflow_instances(id),
    stage_code VARCHAR(100) NOT NULL, sequence_number INTEGER NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    UNIQUE(workflow_id, stage_code)
);
CREATE TABLE IF NOT EXISTS reporting_schema.workflow_assignments (
    id BIGSERIAL PRIMARY KEY, workflow_stage_id BIGINT NOT NULL REFERENCES reporting_schema.workflow_stages(id),
    assigned_user_id BIGINT, assigned_role VARCHAR(100), status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reporting_schema.workflow_assignment_history (
    id BIGSERIAL PRIMARY KEY,
    workflow_assignment_id BIGINT NOT NULL REFERENCES reporting_schema.workflow_assignments(id),
    actor_user_id BIGINT NOT NULL, assigned_user_id BIGINT, assigned_role VARCHAR(100) NOT NULL,
    action VARCHAR(30) NOT NULL, report_version INTEGER NOT NULL, trace_id VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reporting_schema.workflow_approval_history (
    id BIGSERIAL PRIMARY KEY, workflow_stage_id BIGINT NOT NULL REFERENCES reporting_schema.workflow_stages(id),
    actor_user_id BIGINT, actor_type VARCHAR(16) NOT NULL DEFAULT 'USER',
    action VARCHAR(30) NOT NULL, outcome VARCHAR(30) NOT NULL, report_version INTEGER NOT NULL,
    trace_id VARCHAR(100), remarks VARCHAR(1000),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reporting_schema.workflow_queries (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL REFERENCES reporting_schema.workflow_instances(id),
    report_version INTEGER NOT NULL, query_text TEXT NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    raised_by_user_id BIGINT NOT NULL, assigned_user_id BIGINT, assigned_role VARCHAR(100),
    response_text TEXT, response_by_user_id BIGINT, resolved_by_user_id BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reporting_schema.workflow_query_history (
    id BIGSERIAL PRIMARY KEY,
    query_id BIGINT NOT NULL REFERENCES reporting_schema.workflow_queries(id),
    actor_user_id BIGINT NOT NULL, report_version INTEGER NOT NULL,
    action VARCHAR(30) NOT NULL, outcome VARCHAR(30) NOT NULL, remarks TEXT NOT NULL, trace_id VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS reporting_schema.report_records (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, status VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE IF NOT EXISTS reporting_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);

-- Source: notification/01-create-tables.sql
CREATE TABLE IF NOT EXISTS notification_schema.regulatory_queries (
    id BIGSERIAL PRIMARY KEY, title VARCHAR(250) NOT NULL, description TEXT NOT NULL,
    report_id BIGINT, bank_id BIGINT, priority VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    assigned_role VARCHAR(100), assigned_user_id BIGINT, due_date DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, closed_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS notification_schema.query_assignments (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    assigned_user_id BIGINT, assigned_role VARCHAR(100), actor_user_id BIGINT,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, released_at TIMESTAMPTZ
);
CREATE TABLE IF NOT EXISTS notification_schema.query_responses (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    response_text TEXT NOT NULL, responding_user_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS notification_schema.query_clarifications (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    request_text TEXT NOT NULL, response_text TEXT, requested_by BIGINT NOT NULL,
    responded_by BIGINT, requested_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMPTZ
);
CREATE TABLE IF NOT EXISTS notification_schema.query_attachments (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    original_file_name VARCHAR(255) NOT NULL, storage_reference VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL, content_type VARCHAR(150), checksum VARCHAR(64),
    uploaded_user_id BIGINT NOT NULL, uploaded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS notification_schema.query_status_history (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    previous_status VARCHAR(30), new_status VARCHAR(30) NOT NULL, actor_user_id BIGINT,
    reason VARCHAR(1000), created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS notification_schema.notifications (
    id BIGSERIAL PRIMARY KEY, recipient_user_id BIGINT, recipient_role VARCHAR(100),
    notification_type VARCHAR(100) NOT NULL, message VARCHAR(1000) NOT NULL,
    related_entity VARCHAR(100), related_entity_id VARCHAR(100), status VARCHAR(30) NOT NULL DEFAULT 'UNREAD',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, read_at TIMESTAMPTZ
);
CREATE TABLE IF NOT EXISTS notification_schema.notification_records (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, status VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE IF NOT EXISTS notification_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);

-- Source: identity/04-authentication-migration.sql
CREATE TABLE IF NOT EXISTS identity_schema.audit_outbox (
    id BIGSERIAL PRIMARY KEY,
    event_id UUID NOT NULL UNIQUE,
    actor_user_id BIGINT,
    action VARCHAR(100) NOT NULL,
    module VARCHAR(100) NOT NULL DEFAULT 'IDENTITY',
    entity_name VARCHAR(150) NOT NULL,
    entity_id VARCHAR(150) NOT NULL,
    trace_id VARCHAR(128),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING'
);

CREATE INDEX IF NOT EXISTS idx_audit_outbox_pending
ON identity_schema.audit_outbox(status, created_at);

CREATE INDEX IF NOT EXISTS idx_refresh_token_session
ON identity_schema.refresh_tokens(session_id);

CREATE INDEX IF NOT EXISTS idx_reset_token_pending
ON identity_schema.password_reset_tokens(user_id, consumed_at, expires_at);
CREATE INDEX IF NOT EXISTS idx_user_access_codes_user_purpose_state
ON identity_schema.user_access_codes(user_id, purpose, expires_at);
CREATE INDEX IF NOT EXISTS idx_user_access_codes_batch
ON identity_schema.user_access_codes(batch_id);

-- Source: identity/04-audit-outbox-delivery.sql
ALTER TABLE identity_schema.audit_outbox
    ADD COLUMN IF NOT EXISTS attempt_count INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS next_attempt_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS claimed_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS delivered_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS last_error_code VARCHAR(100),
    ADD COLUMN IF NOT EXISTS payload TEXT;

UPDATE identity_schema.audit_outbox
SET next_attempt_at = COALESCE(next_attempt_at, created_at);

ALTER TABLE identity_schema.audit_outbox
    ALTER COLUMN next_attempt_at SET NOT NULL,
    ALTER COLUMN next_attempt_at SET DEFAULT CURRENT_TIMESTAMP;

-- Source: calculation/03-calculation-batches.sql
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

-- Source: calculation/04-calculation-history-audit-columns.sql
ALTER TABLE calculation_schema.calculation_history
    ADD COLUMN IF NOT EXISTS previous_status VARCHAR(30);

ALTER TABLE calculation_schema.calculation_history
    ADD COLUMN IF NOT EXISTS new_status VARCHAR(30);

ALTER TABLE calculation_schema.calculation_history
    ADD COLUMN IF NOT EXISTS correlation_id VARCHAR(128);

-- Source: reconciliation/03-approval-case-uniqueness.sql
-- Verify and resolve pre-existing duplicate investigation approvals before applying.
CREATE UNIQUE INDEX IF NOT EXISTS idx_approval_case_investigation_unique
    ON reconciliation_schema.approval_cases(investigation_id);
CREATE INDEX IF NOT EXISTS idx_business_exception_bank_status
    ON reconciliation_schema.business_exception_records(bank_id, status);
CREATE INDEX IF NOT EXISTS idx_investigation_exception_status
    ON reconciliation_schema.investigation_cases(exception_id, status);

-- Source: reconciliation/04-investigation-optimistic-locking.sql
ALTER TABLE reconciliation_schema.investigation_cases
    ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

-- Source: identity/02-create-indexes.sql
CREATE INDEX IF NOT EXISTS idx_users_status ON identity_schema.users(status);
CREATE INDEX IF NOT EXISTS idx_user_bank_access_bank ON identity_schema.user_bank_access(bank_id);
CREATE INDEX IF NOT EXISTS idx_sessions_user_status ON identity_schema.user_sessions(user_id, status);
CREATE INDEX IF NOT EXISTS idx_sessions_expiry ON identity_schema.user_sessions(expires_at);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user ON identity_schema.refresh_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_password_history_user_date ON identity_schema.password_history(user_id, changed_at DESC);
CREATE INDEX IF NOT EXISTS idx_reset_tokens_user_expiry ON identity_schema.password_reset_tokens(user_id, expires_at);

-- Source: configuration/02-create-indexes.sql
CREATE INDEX IF NOT EXISTS idx_code_master_type ON configuration_schema.code_masters(code_type, status);
CREATE INDEX IF NOT EXISTS idx_configuration_module ON configuration_schema.system_configurations(module_id);
CREATE INDEX IF NOT EXISTS idx_configuration_history_config ON configuration_schema.configuration_history(configuration_id, changed_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_actor ON configuration_schema.audit_trails(actor_user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_module ON configuration_schema.audit_trails(module, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_entity ON configuration_schema.audit_trails(entity_name, entity_id);

-- Source: ingestion/02-create-indexes.sql
CREATE INDEX IF NOT EXISTS idx_data_feed_source ON ingestion_schema.data_feeds(source_system_id);
CREATE INDEX IF NOT EXISTS idx_schedule_feed_status ON ingestion_schema.ingestion_schedules(data_feed_id, status);
CREATE INDEX IF NOT EXISTS idx_schedule_run_status ON ingestion_schema.ingestion_schedule_runs(schedule_id, status);
CREATE INDEX IF NOT EXISTS idx_submission_bank_period ON ingestion_schema.data_submissions(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_submission_status ON ingestion_schema.data_submissions(submission_status, processing_status);
CREATE INDEX IF NOT EXISTS idx_submission_errors_submission ON ingestion_schema.submission_errors(submission_id);

-- Source: reconciliation/02-create-indexes.sql
CREATE INDEX IF NOT EXISTS idx_validation_run_file ON reconciliation_schema.validation_runs(data_quality_file_id);
CREATE INDEX IF NOT EXISTS idx_dq_file_bank_created ON reconciliation_schema.data_quality_files(bank_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_validation_result_run ON reconciliation_schema.validation_results(validation_run_id);
CREATE INDEX IF NOT EXISTS idx_validation_issue_status ON reconciliation_schema.validation_issues(status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_reconciliation_bank_period ON reconciliation_schema.reconciliation_runs(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_reconciliation_result_run ON reconciliation_schema.reconciliation_results(reconciliation_run_id);
CREATE INDEX IF NOT EXISTS idx_exception_status ON reconciliation_schema.business_exception_records(status);
CREATE INDEX IF NOT EXISTS idx_investigation_status ON reconciliation_schema.investigation_cases(status);
CREATE INDEX IF NOT EXISTS idx_approval_status ON reconciliation_schema.approval_cases(status);

-- Source: calculation/02-create-indexes.sql
CREATE INDEX IF NOT EXISTS idx_calculation_bank_period ON calculation_schema.calculation_runs(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_calculation_type_status ON calculation_schema.calculation_runs(calculation_type, status);
CREATE INDEX IF NOT EXISTS idx_calculation_result_run ON calculation_schema.calculation_results(calculation_run_id);
CREATE INDEX IF NOT EXISTS idx_calculation_history_run ON calculation_schema.calculation_history(calculation_run_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_calculation_approval_run ON calculation_schema.calculation_approvals(calculation_run_id);

-- Source: reporting/02-create-indexes.sql
CREATE INDEX IF NOT EXISTS idx_report_request_bank_period ON reporting_schema.report_requests(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_report_request_bank_status ON reporting_schema.report_requests(bank_id, status);
CREATE INDEX IF NOT EXISTS idx_report_request_bank_created ON reporting_schema.report_requests(bank_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_report_template_type ON reporting_schema.report_templates(report_type, status);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_bank_period ON reporting_schema.regulatory_reports(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_bank_approval ON reporting_schema.regulatory_reports(bank_id, approval_status);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_bank_submission ON reporting_schema.regulatory_reports(bank_id, submission_status);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_bank_created ON reporting_schema.regulatory_reports(bank_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_status ON reporting_schema.regulatory_reports(generation_status, approval_status);
CREATE INDEX IF NOT EXISTS idx_workflow_report_version ON reporting_schema.workflow_instances(report_id, report_version);
CREATE INDEX IF NOT EXISTS idx_workflow_query_version_status ON reporting_schema.workflow_queries(workflow_id, report_version, status);
CREATE INDEX IF NOT EXISTS idx_workflow_query_history_query_created
    ON reporting_schema.workflow_query_history(query_id, created_at);
CREATE INDEX IF NOT EXISTS idx_workflow_assignment_stage
    ON reporting_schema.workflow_assignments(workflow_stage_id, status);
CREATE INDEX IF NOT EXISTS idx_workflow_assignment_history_assignment_created
    ON reporting_schema.workflow_assignment_history(workflow_assignment_id, created_at);
CREATE INDEX IF NOT EXISTS idx_workflow_approval_stage_version ON reporting_schema.workflow_approval_history(workflow_stage_id, report_version);
CREATE UNIQUE INDEX IF NOT EXISTS uq_workflow_approval_stage_version
    ON reporting_schema.workflow_approval_history(workflow_stage_id, report_version)
    WHERE actor_type = 'USER' AND action IN ('APPROVED', 'REJECTED');
CREATE UNIQUE INDEX IF NOT EXISTS uq_workflow_internal_submission_stage_version
    ON reporting_schema.workflow_approval_history(workflow_stage_id, report_version)
    WHERE actor_type = 'USER' AND action = 'INTERNAL_SUBMISSION_EXECUTED';
CREATE UNIQUE INDEX IF NOT EXISTS uq_workflow_system_gate_stage_version
    ON reporting_schema.workflow_approval_history(workflow_stage_id, report_version)
    WHERE actor_type = 'SYSTEM' AND action = 'INTERNAL_REGULATORY_GATE_SATISFIED';
CREATE INDEX IF NOT EXISTS idx_supporting_document_report ON reporting_schema.supporting_documents(report_id);
CREATE INDEX IF NOT EXISTS idx_workflow_assignment_status ON reporting_schema.workflow_assignments(status);

-- Source: notification/02-create-indexes.sql
CREATE INDEX IF NOT EXISTS idx_query_bank_status ON notification_schema.regulatory_queries(bank_id, status);
CREATE INDEX IF NOT EXISTS idx_query_assignee ON notification_schema.regulatory_queries(assigned_user_id, status);
CREATE INDEX IF NOT EXISTS idx_query_due_date ON notification_schema.regulatory_queries(due_date);
CREATE INDEX IF NOT EXISTS idx_query_response_query ON notification_schema.query_responses(query_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_query_history_query ON notification_schema.query_status_history(query_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_notification_recipient ON notification_schema.notifications(recipient_user_id, status);

-- Source: identity/03-initial-data.sql
INSERT INTO identity_schema.roles(name, description) VALUES
('ADMIN','System administrator'), ('OPERATOR','Operations user'), ('ANALYST','Risk analyst'),
('REPORT_VIEWER','Regulatory report viewer'), ('AUDITOR','Audit reviewer')
ON CONFLICT (name) DO NOTHING;
INSERT INTO identity_schema.password_policies(id, minimum_length, maximum_length, expiry_days,
    lockout_attempts, require_uppercase, require_lowercase, require_digit, require_special, history_count)
VALUES (1, 12, 128, 90, 5, TRUE, TRUE, TRUE, TRUE, 5)
ON CONFLICT (id) DO NOTHING;

INSERT INTO identity_schema.permissions(code, name) VALUES
('USER_CREATE','Create users'), ('USER_UPDATE','Update users'), ('USER_READ','Read users'),
('USER_UNLOCK','Unlock users'), ('ROLE_CREATE','Create roles'), ('ROLE_UPDATE','Update roles'),
('ROLE_READ','Read roles'), ('ROLE_DELETE','Delete roles'), ('BANK_CREATE','Create banks'),
('BANK_UPDATE','Update banks'), ('BANK_READ','Read banks'),
('BANK_ACCESS_READ','Read bank access'), ('BANK_ACCESS_UPDATE','Update bank access'),
('PASSWORD_POLICY_READ','Read password policy'), ('PASSWORD_POLICY_UPDATE','Update password policy'),
('PASSWORD_HISTORY_READ','Read password history'), ('SESSION_READ','Read sessions'),
('SESSION_TERMINATE','Terminate sessions'), ('DASHBOARD_READ','Read user dashboard'),
('PASSWORD_CHANGE','Change password'), ('PROFILE_READ','Read profile'), ('PROFILE_UPDATE','Update profile'),
('CODE_MASTER_CREATE','Create code masters'), ('CODE_MASTER_UPDATE','Update code masters'),
('CODE_MASTER_READ','Read code masters'), ('CODE_MASTER_DELETE','Delete code masters'),
('MODULE_CREATE','Create modules'), ('MODULE_UPDATE','Update modules'), ('MODULE_READ','Read modules'),
('MODULE_DELETE','Delete modules'), ('CONFIGURATION_CREATE','Create configurations'),
('CONFIGURATION_UPDATE','Update configurations'), ('CONFIGURATION_READ','Read configurations'),
('CONFIGURATION_DELETE','Delete configurations'), ('LOOKUP_READ','Read lookups'),
('AUDIT_CREATE','Create audit events'), ('AUDIT_READ','Read audit events'),
('SOURCE_SYSTEM_CREATE','Create source systems'), ('SOURCE_SYSTEM_UPDATE','Update source systems'),
('SOURCE_SYSTEM_READ','Read source systems'), ('SOURCE_SYSTEM_DELETE','Delete source systems'),
('DATA_FEED_CREATE','Create data feeds'), ('DATA_FEED_UPDATE','Update data feeds'),
('DATA_FEED_READ','Read data feeds'), ('DATA_FEED_DELETE','Delete data feeds'),
('INGESTION_SCHEDULE_CREATE','Create ingestion schedules'), ('INGESTION_SCHEDULE_UPDATE','Update ingestion schedules'),
('INGESTION_SCHEDULE_READ','Read ingestion schedules'), ('DATA_SUBMISSION_CREATE','Create submissions'),
('DATA_SUBMISSION_READ','Read submissions'), ('DATA_SUBMISSION_DELETE','Delete submissions'),
('INGESTION_READ','Read ingestion'), ('DQ_UPDATE','Update data quality'), ('DQ_READ','Read data quality'),
('RECONCILIATION_EXECUTE','Execute reconciliation'), ('RECONCILIATION_READ','Read reconciliation'),
('VARIANCE_ANALYSIS_EXECUTE','Execute variance analysis'), ('VARIANCE_ANALYSIS_READ','Read variance analysis'),
('EXCEPTION_CREATE','Create exceptions'), ('EXCEPTION_READ','Read exceptions'),
('ROOT_CAUSE_READ','Read root causes'), ('INVESTIGATION_UPDATE','Update investigations'),
('INVESTIGATION_READ','Read investigations'), ('APPROVAL_UPDATE','Update approvals'),
('CALCULATION_EXECUTE','Execute calculations'), ('CALCULATION_READ','Read calculations'),
('CALCULATION_APPROVE','Approve or reject calculation results'),
('REPORT_REQUEST_CREATE','Create report requests'), ('REPORT_REQUEST_UPDATE','Update report requests'),
('REPORT_REQUEST_CANCEL','Cancel report requests'),
('REPORT_REQUEST_READ','Read report requests'), ('REPORT_TEMPLATE_CREATE','Create report templates'),
('REPORT_TEMPLATE_UPDATE','Update report templates'), ('REPORT_TEMPLATE_READ','Read report templates'),
('REPORT_UPDATE','Update reports'), ('REPORT_READ','Read reports'),
('REPORT_GENERATE','Generate or regenerate reports'), ('REPORT_APPROVE','Approve or reject reports'),
('REPORT_RISK_REVIEW','Perform the independent report Risk review'),
('REPORT_FINANCE_REVIEW','Perform the independent report Finance review'),
('REPORT_COMPLIANCE_APPROVE','Clear report Compliance requirements'),
('REPORT_MANAGEMENT_APPROVE','Provide final report management approval and submission authorization'),
('REPORT_REGULATORY_REVIEW','Independently review an internally submitted report'),
('REPORT_SUBMIT','Submit reports'), ('REPORT_EXPORT','Export reports'), ('REPORT_ARCHIVE','Archive reports'),
('DOCUMENT_CREATE','Create documents'), ('DOCUMENT_READ','Read documents'), ('DOCUMENT_DELETE','Delete documents'),
('WORKFLOW_UPDATE','Update workflows'), ('WORKFLOW_READ','Read workflows'),
('WORKFLOW_CREATE','Create workflows'), ('WORKFLOW_ASSIGN','Assign or reassign workflows'),
('WORKFLOW_APPROVE','Approve or reject workflows'),
('QUERY_UPDATE','Update queries'), ('QUERY_READ','Read queries'), ('QUERY_DELETE','Delete queries'),
('AUDIT_EXPORT','Export audit trails'), ('CODE_MASTER_UPLOAD','Upload code masters'),
('SCHEDULE_EXECUTE','Execute ingestion schedules'), ('SCHEDULE_PAUSE','Pause ingestion schedules'),
('SCHEDULE_RESUME','Resume ingestion schedules'),
('SUBMISSION_ARCHIVE','Archive submissions'), ('SUBMISSION_DOWNLOAD','Download submissions'),
('SUBMISSION_REPROCESS','Reprocess submissions'), ('SUBMISSION_RETRY','Retry submissions'),
('SUBMISSION_SUBMIT','Submit submissions for DQ'), ('SUBMISSION_VALIDATE','Validate submissions')
ON CONFLICT (code) DO NOTHING;

INSERT INTO identity_schema.permissions(code, name, description)
VALUES (
    'USER_ACCESS_CODE_MANAGE',
    'Manage employee access-code batches',
    'Generate, inspect, and revoke employee OTP batches'
)
ON CONFLICT (code) DO NOTHING;

INSERT INTO identity_schema.role_permissions(role_id, permission_id)
SELECT role.id, permission.id
FROM identity_schema.roles AS role
JOIN identity_schema.permissions AS permission
  ON permission.code = 'USER_ACCESS_CODE_MANAGE'
WHERE role.name IN ('ADMIN', 'Super Admin')
ON CONFLICT DO NOTHING;

-- Source: configuration/03-initial-data.sql
INSERT INTO configuration_schema.module_masters(code, name) VALUES
('IDENTITY','Identity and Access'), ('CONFIGURATION','Configuration'), ('INGESTION','Data Ingestion'),
('RECONCILIATION','Reconciliation'), ('CALCULATION','Calculation'), ('REPORTING','Reporting'),
('NOTIFICATION','Query Management')
ON CONFLICT (code) DO NOTHING;

-- Source: identity/05-narrow-rbac-permissions.sql
INSERT INTO identity_schema.permissions(code, name) VALUES
    ('CALCULATION_APPROVE', 'Approve or reject calculation results'),
    ('REPORT_REQUEST_CANCEL', 'Cancel report requests'),
    ('REPORT_GENERATE', 'Generate or regenerate reports'),
    ('REPORT_APPROVE', 'Approve or reject reports'),
    ('REPORT_SUBMIT', 'Submit reports'),
    ('REPORT_EXPORT', 'Export reports'),
    ('REPORT_ARCHIVE', 'Archive reports'),
    ('WORKFLOW_CREATE', 'Create workflows'),
    ('WORKFLOW_ASSIGN', 'Assign or reassign workflows'),
    ('WORKFLOW_APPROVE', 'Approve or reject workflows')
ON CONFLICT (code) DO NOTHING;

UPDATE identity_schema.permissions
SET status = 'INACTIVE'
WHERE code IN ('REPORT_UPDATE', 'WORKFLOW_UPDATE');

-- Source: identity/06-report-stage-permissions.sql
INSERT INTO identity_schema.permissions(code, name) VALUES
    ('REPORT_RISK_REVIEW', 'Perform the independent report Risk review'),
    ('REPORT_FINANCE_REVIEW', 'Perform the independent report Finance review'),
    ('REPORT_COMPLIANCE_APPROVE', 'Clear report Compliance requirements'),
    ('REPORT_MANAGEMENT_APPROVE', 'Provide final report management approval and submission authorization'),
    ('REPORT_REGULATORY_REVIEW', 'Independently review an internally submitted report')
ON CONFLICT (code) DO NOTHING;

-- Source: JPA auditing migrations (per-service SQL without nested transaction wrappers)

-- Source: identity/08-jpa-auditing.sql
ALTER TABLE identity_schema.audit_outbox
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.banks
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.identity_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.logins
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.otp_attempt_rate_limits
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.password_history
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.password_policies
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.password_reset_tokens
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.permissions
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.refresh_tokens
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.regulatory_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.roles
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.role_permissions
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.users
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.user_access_codes
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS audit_created_by VARCHAR(255);

ALTER TABLE identity_schema.user_bank_access
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.user_profiles
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.user_roles
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE identity_schema.user_sessions
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

-- Source: configuration/04-jpa-auditing.sql
ALTER TABLE configuration_schema.audit_trails
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE configuration_schema.code_masters
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE configuration_schema.configuration_history
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE configuration_schema.configuration_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE configuration_schema.module_masters
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE configuration_schema.regulatory_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE configuration_schema.system_configurations
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

-- Source: ingestion/03-jpa-auditing.sql
ALTER TABLE ingestion_schema.data_feeds
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE ingestion_schema.data_submissions
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE ingestion_schema.ingestion_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE ingestion_schema.ingestion_schedules
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE ingestion_schema.ingestion_schedule_runs
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE ingestion_schema.regulatory_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE ingestion_schema.source_systems
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE ingestion_schema.submission_errors
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

-- Source: calculation/05-jpa-auditing.sql
ALTER TABLE calculation_schema.calculation_approvals
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE calculation_schema.calculation_batches
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS audit_created_by VARCHAR(255);

ALTER TABLE calculation_schema.calculation_batch_modules
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE calculation_schema.calculation_history
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE calculation_schema.calculation_results
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE calculation_schema.calculation_runs
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE calculation_schema.calculation_snapshots
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS audit_created_by VARCHAR(255);

ALTER TABLE calculation_schema.capital_results
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE calculation_schema.leverage_results
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE calculation_schema.liquidity_results
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE calculation_schema.regulatory_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE calculation_schema.rwa_results
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

-- Source: reconciliation/05-jpa-auditing.sql
ALTER TABLE reconciliation_schema.approval_cases
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.business_exception_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.data_quality_files
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.exception_categories
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.investigation_cases
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.investigation_findings
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.reconciliation_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.reconciliation_results
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.reconciliation_runs
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.regulatory_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.root_cause_categories
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.validation_issues
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.validation_results
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.validation_rules
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.validation_runs
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reconciliation_schema.variance_analysis
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

-- Source: reporting/03-jpa-auditing.sql
ALTER TABLE reporting_schema.regulatory_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.regulatory_reports
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.report_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.report_requests
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.report_templates
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.report_template_versions
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.supporting_documents
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.workflow_approval_history
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.workflow_assignments
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.workflow_assignment_history
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.workflow_instances
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.workflow_queries
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.workflow_query_history
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE reporting_schema.workflow_stages
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

-- Source: notification/03-jpa-auditing.sql
ALTER TABLE notification_schema.notifications
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE notification_schema.notification_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE notification_schema.query_assignments
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE notification_schema.query_attachments
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE notification_schema.query_clarifications
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE notification_schema.query_responses
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE notification_schema.query_status_history
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE notification_schema.regulatory_queries
    ADD COLUMN IF NOT EXISTS created_by VARCHAR(255),
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE notification_schema.regulatory_records
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

COMMIT;
