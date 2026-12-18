CREATE INDEX IF NOT EXISTS idx_calculation_bank_period ON calculation_schema.calculation_runs(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_calculation_type_status ON calculation_schema.calculation_runs(calculation_type, status);
CREATE INDEX IF NOT EXISTS idx_calculation_result_run ON calculation_schema.calculation_results(calculation_run_id);
CREATE INDEX IF NOT EXISTS idx_calculation_history_run ON calculation_schema.calculation_history(calculation_run_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_calculation_approval_run ON calculation_schema.calculation_approvals(calculation_run_id);
