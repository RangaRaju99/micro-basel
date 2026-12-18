CREATE TABLE IF NOT EXISTS identity_schema.audit_outbox (
    id BIGSERIAL PRIMARY KEY,
    event_id UUID NOT NULL UNIQUE,
    actor_user_id BIGINT,
    action VARCHAR(100) NOT NULL,
    module VARCHAR(100) NOT NULL DEFAULT 'IDENTITY',
    entity_name VARCHAR(150) NOT NULL,
    entity_id VARCHAR(150) NOT NULL,
    trace_id VARCHAR(128),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING'
);

CREATE INDEX IF NOT EXISTS idx_audit_outbox_pending
ON identity_schema.audit_outbox(status, created_at);

CREATE INDEX IF NOT EXISTS idx_refresh_token_session
ON identity_schema.refresh_tokens(session_id);

CREATE INDEX IF NOT EXISTS idx_reset_token_pending
ON identity_schema.password_reset_tokens(user_id, consumed_at, expires_at);
