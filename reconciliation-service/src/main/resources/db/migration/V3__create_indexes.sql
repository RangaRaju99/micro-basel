CREATE INDEX IF NOT EXISTS idx_validation_run_file ON reconciliation_schema.validation_runs(data_quality_file_id);
CREATE INDEX IF NOT EXISTS idx_dq_file_bank_created ON reconciliation_schema.data_quality_files(bank_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_validation_result_run ON reconciliation_schema.validation_results(validation_run_id);
CREATE INDEX IF NOT EXISTS idx_validation_issue_status ON reconciliation_schema.validation_issues(status, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_reconciliation_bank_period ON reconciliation_schema.reconciliation_runs(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_reconciliation_result_run ON reconciliation_schema.reconciliation_results(reconciliation_run_id);
CREATE INDEX IF NOT EXISTS idx_exception_status ON reconciliation_schema.business_exception_records(status);
CREATE INDEX IF NOT EXISTS idx_investigation_status ON reconciliation_schema.investigation_cases(status);
CREATE INDEX IF NOT EXISTS idx_approval_status ON reconciliation_schema.approval_cases(status);
