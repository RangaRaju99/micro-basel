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
