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
