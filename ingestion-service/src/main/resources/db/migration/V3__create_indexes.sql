CREATE INDEX IF NOT EXISTS idx_data_feed_source ON ingestion_schema.data_feeds(source_system_id);
CREATE INDEX IF NOT EXISTS idx_schedule_feed_status ON ingestion_schema.ingestion_schedules(data_feed_id, status);
CREATE INDEX IF NOT EXISTS idx_schedule_run_status ON ingestion_schema.ingestion_schedule_runs(schedule_id, status);
CREATE INDEX IF NOT EXISTS idx_submission_bank_period ON ingestion_schema.data_submissions(bank_id, reporting_period);
CREATE INDEX IF NOT EXISTS idx_submission_status ON ingestion_schema.data_submissions(submission_status, processing_status);
CREATE INDEX IF NOT EXISTS idx_submission_errors_submission ON ingestion_schema.submission_errors(submission_id);
