-- Align existing Reporting schemas with the report workflow model and backfill
-- workflow versions before applying the version-scoped uniqueness constraints.

ALTER TABLE reporting_schema.regulatory_reports
    ADD COLUMN IF NOT EXISTS created_by_user_id BIGINT;

ALTER TABLE reporting_schema.workflow_instances
    ADD COLUMN IF NOT EXISTS report_version INTEGER NOT NULL DEFAULT 1,
    ADD COLUMN IF NOT EXISTS created_by_user_id BIGINT;

UPDATE reporting_schema.workflow_instances AS workflow
SET report_version = report.report_version
FROM reporting_schema.regulatory_reports AS report
WHERE workflow.report_id = report.id
  AND workflow.report_version IS DISTINCT FROM report.report_version;

ALTER TABLE reporting_schema.workflow_approval_history
    ALTER COLUMN actor_user_id DROP NOT NULL,
    ADD COLUMN IF NOT EXISTS actor_type VARCHAR(16) NOT NULL DEFAULT 'USER',
    ADD COLUMN IF NOT EXISTS outcome VARCHAR(30),
    ADD COLUMN IF NOT EXISTS report_version INTEGER,
    ADD COLUMN IF NOT EXISTS trace_id VARCHAR(100);

UPDATE reporting_schema.workflow_approval_history AS history
SET report_version = workflow.report_version
FROM reporting_schema.workflow_stages AS stage
JOIN reporting_schema.workflow_instances AS workflow ON workflow.id = stage.workflow_id
WHERE history.workflow_stage_id = stage.id
  AND history.report_version IS NULL;

UPDATE reporting_schema.workflow_approval_history
SET outcome = action
WHERE outcome IS NULL;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM reporting_schema.workflow_approval_history
        WHERE report_version IS NULL OR outcome IS NULL
    ) THEN
        RAISE EXCEPTION 'Cannot complete workflow-history backfill; resolve rows without a report version or outcome';
    END IF;
END
$$;

ALTER TABLE reporting_schema.workflow_approval_history
    ALTER COLUMN report_version SET NOT NULL,
    ALTER COLUMN outcome SET NOT NULL;

CREATE TABLE IF NOT EXISTS reporting_schema.workflow_assignment_history (
    id BIGSERIAL PRIMARY KEY,
    workflow_assignment_id BIGINT NOT NULL REFERENCES reporting_schema.workflow_assignments(id),
    actor_user_id BIGINT NOT NULL,
    assigned_user_id BIGINT,
    assigned_role VARCHAR(100) NOT NULL,
    action VARCHAR(30) NOT NULL,
    report_version INTEGER NOT NULL,
    trace_id VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS reporting_schema.workflow_queries (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL REFERENCES reporting_schema.workflow_instances(id),
    report_version INTEGER NOT NULL,
    query_text TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    raised_by_user_id BIGINT NOT NULL,
    assigned_user_id BIGINT,
    assigned_role VARCHAR(100),
    response_text TEXT,
    response_by_user_id BIGINT,
    resolved_by_user_id BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS reporting_schema.workflow_query_history (
    id BIGSERIAL PRIMARY KEY,
    query_id BIGINT NOT NULL REFERENCES reporting_schema.workflow_queries(id),
    actor_user_id BIGINT NOT NULL,
    report_version INTEGER NOT NULL,
    action VARCHAR(30) NOT NULL,
    outcome VARCHAR(30) NOT NULL,
    remarks TEXT NOT NULL,
    trace_id VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM reporting_schema.workflow_approval_history
        WHERE actor_type = 'USER'
          AND action IN ('APPROVED', 'REJECTED')
        GROUP BY workflow_stage_id, report_version
        HAVING count(*) > 1
    ) THEN
        RAISE EXCEPTION 'Duplicate decisions exist for a workflow stage version; resolve them before applying this migration';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM reporting_schema.workflow_approval_history
        WHERE actor_type = 'USER'
          AND action = 'INTERNAL_SUBMISSION_EXECUTED'
        GROUP BY workflow_stage_id, report_version
        HAVING count(*) > 1
    ) THEN
        RAISE EXCEPTION 'Duplicate internal submissions exist for a workflow stage version; resolve them before applying this migration';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM reporting_schema.workflow_approval_history
        WHERE actor_type = 'SYSTEM'
          AND action = 'INTERNAL_REGULATORY_GATE_SATISFIED'
        GROUP BY workflow_stage_id, report_version
        HAVING count(*) > 1
    ) THEN
        RAISE EXCEPTION 'Duplicate internal gate events exist for a workflow stage version; resolve them before applying this migration';
    END IF;
END
$$;

CREATE INDEX IF NOT EXISTS idx_workflow_report_version
    ON reporting_schema.workflow_instances(report_id, report_version);
CREATE INDEX IF NOT EXISTS idx_workflow_query_version_status
    ON reporting_schema.workflow_queries(workflow_id, report_version, status);
CREATE INDEX IF NOT EXISTS idx_workflow_query_history_query_created
    ON reporting_schema.workflow_query_history(query_id, created_at);
CREATE INDEX IF NOT EXISTS idx_workflow_assignment_stage
    ON reporting_schema.workflow_assignments(workflow_stage_id, status);
CREATE INDEX IF NOT EXISTS idx_workflow_assignment_history_assignment_created
    ON reporting_schema.workflow_assignment_history(workflow_assignment_id, created_at);
CREATE INDEX IF NOT EXISTS idx_workflow_approval_stage_version
    ON reporting_schema.workflow_approval_history(workflow_stage_id, report_version);
CREATE INDEX IF NOT EXISTS idx_report_request_bank_status
    ON reporting_schema.report_requests(bank_id, status);
CREATE INDEX IF NOT EXISTS idx_report_request_bank_created
    ON reporting_schema.report_requests(bank_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_bank_approval
    ON reporting_schema.regulatory_reports(bank_id, approval_status);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_bank_submission
    ON reporting_schema.regulatory_reports(bank_id, submission_status);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_bank_created
    ON reporting_schema.regulatory_reports(bank_id, created_at DESC);
CREATE UNIQUE INDEX IF NOT EXISTS uq_workflow_approval_stage_version
    ON reporting_schema.workflow_approval_history(workflow_stage_id, report_version)
    WHERE actor_type = 'USER' AND action IN ('APPROVED', 'REJECTED');
CREATE UNIQUE INDEX IF NOT EXISTS uq_workflow_internal_submission_stage_version
    ON reporting_schema.workflow_approval_history(workflow_stage_id, report_version)
    WHERE actor_type = 'USER' AND action = 'INTERNAL_SUBMISSION_EXECUTED';
CREATE UNIQUE INDEX IF NOT EXISTS uq_workflow_system_gate_stage_version
    ON reporting_schema.workflow_approval_history(workflow_stage_id, report_version)
    WHERE actor_type = 'SYSTEM' AND action = 'INTERNAL_REGULATORY_GATE_SATISFIED';
