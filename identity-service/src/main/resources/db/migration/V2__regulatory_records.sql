CREATE TABLE IF NOT EXISTS regulatory_records (
 id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(100) NOT NULL, operation VARCHAR(255) NOT NULL,
 status VARCHAR(40) NOT NULL, created_by VARCHAR(120) NOT NULL, created_at TIMESTAMPTZ NOT NULL,
 payload TEXT
);
CREATE INDEX IF NOT EXISTS idx_regulatory_records_type_time ON regulatory_records(resource_type, created_at DESC);
