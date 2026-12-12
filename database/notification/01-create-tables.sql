CREATE TABLE IF NOT EXISTS notification_schema.regulatory_queries (
    id BIGSERIAL PRIMARY KEY, title VARCHAR(250) NOT NULL, description TEXT NOT NULL,
    report_id BIGINT, bank_id BIGINT, priority VARCHAR(30) NOT NULL DEFAULT 'NORMAL',
    assigned_role VARCHAR(100), assigned_user_id BIGINT, due_date DATE,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN', created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, closed_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS notification_schema.query_assignments (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    assigned_user_id BIGINT, assigned_role VARCHAR(100), actor_user_id BIGINT,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, released_at TIMESTAMPTZ
);
CREATE TABLE IF NOT EXISTS notification_schema.query_responses (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    response_text TEXT NOT NULL, responding_user_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS notification_schema.query_clarifications (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    request_text TEXT NOT NULL, response_text TEXT, requested_by BIGINT NOT NULL,
    responded_by BIGINT, requested_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMPTZ
);
CREATE TABLE IF NOT EXISTS notification_schema.query_attachments (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    original_file_name VARCHAR(255) NOT NULL, storage_reference VARCHAR(500) NOT NULL,
    file_size BIGINT NOT NULL, content_type VARCHAR(150), checksum VARCHAR(64),
    uploaded_user_id BIGINT NOT NULL, uploaded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS notification_schema.query_status_history (
    id BIGSERIAL PRIMARY KEY, query_id BIGINT NOT NULL REFERENCES notification_schema.regulatory_queries(id),
    previous_status VARCHAR(30), new_status VARCHAR(30) NOT NULL, actor_user_id BIGINT,
    reason VARCHAR(1000), created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS notification_schema.notifications (
    id BIGSERIAL PRIMARY KEY, recipient_user_id BIGINT, recipient_role VARCHAR(100),
    notification_type VARCHAR(100) NOT NULL, message VARCHAR(1000) NOT NULL,
    related_entity VARCHAR(100), related_entity_id VARCHAR(100), status VARCHAR(30) NOT NULL DEFAULT 'UNREAD',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, read_at TIMESTAMPTZ
);
CREATE TABLE IF NOT EXISTS notification_schema.notification_records (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, status VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE IF NOT EXISTS notification_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);
