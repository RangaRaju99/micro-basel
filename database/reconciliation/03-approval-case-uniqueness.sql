-- Verify and resolve pre-existing duplicate investigation approvals before applying.
CREATE UNIQUE INDEX IF NOT EXISTS idx_approval_case_investigation_unique
    ON reconciliation_schema.approval_cases(investigation_id);
CREATE INDEX IF NOT EXISTS idx_business_exception_bank_status
    ON reconciliation_schema.business_exception_records(bank_id, status);
CREATE INDEX IF NOT EXISTS idx_investigation_exception_status
    ON reconciliation_schema.investigation_cases(exception_id, status);
