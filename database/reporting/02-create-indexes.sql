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
