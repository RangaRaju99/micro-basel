CREATE INDEX IF NOT EXISTS idx_report_request_bank_period ON reporting_schema.report_requests(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_report_template_type ON reporting_schema.report_templates(report_type, status);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_bank_period ON reporting_schema.regulatory_reports(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_regulatory_report_status ON reporting_schema.regulatory_reports(generation_status, approval_status);
CREATE INDEX IF NOT EXISTS idx_supporting_document_report ON reporting_schema.supporting_documents(report_id);
CREATE INDEX IF NOT EXISTS idx_workflow_assignment_status ON reporting_schema.workflow_assignments(status);
