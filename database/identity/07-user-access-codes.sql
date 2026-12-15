-- Additive OTP storage and authorization migration for an existing Identity schema.
BEGIN;

CREATE TABLE IF NOT EXISTS identity_schema.user_access_codes (
    id BIGSERIAL PRIMARY KEY,
    batch_id UUID NOT NULL,
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    code_hash VARCHAR(60) NOT NULL,
    purpose VARCHAR(30) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    used_at TIMESTAMPTZ,
    failed_attempts INTEGER NOT NULL DEFAULT 0,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT REFERENCES identity_schema.users(id) ON DELETE SET NULL,
    CONSTRAINT chk_user_access_code_purpose
        CHECK (purpose IN ('LOGIN', 'PASSWORD_RESET')),
    CONSTRAINT chk_user_access_code_failed_attempts
        CHECK (failed_attempts >= 0)
);

CREATE TABLE IF NOT EXISTS identity_schema.otp_attempt_rate_limits (
    subject_hash VARCHAR(64) NOT NULL,
    purpose VARCHAR(30) NOT NULL,
    window_started_at TIMESTAMPTZ NOT NULL,
    request_count INTEGER NOT NULL,
    PRIMARY KEY (subject_hash, purpose),
    CONSTRAINT chk_otp_rate_limit_purpose
        CHECK (purpose IN ('LOGIN', 'PASSWORD_RESET')),
    CONSTRAINT chk_otp_rate_limit_request_count CHECK (request_count > 0)
);

CREATE INDEX IF NOT EXISTS idx_user_access_codes_user_purpose_state
    ON identity_schema.user_access_codes(user_id, purpose, expires_at);
CREATE INDEX IF NOT EXISTS idx_user_access_codes_batch
    ON identity_schema.user_access_codes(batch_id);

INSERT INTO identity_schema.permissions(code, name, description)
VALUES (
    'USER_ACCESS_CODE_MANAGE',
    'Manage employee access-code batches',
    'Generate, inspect, and revoke employee OTP batches'
)
ON CONFLICT (code) DO NOTHING;

INSERT INTO identity_schema.role_permissions(role_id, permission_id)
SELECT role.id, permission.id
FROM identity_schema.roles AS role
JOIN identity_schema.permissions AS permission
  ON permission.code = 'USER_ACCESS_CODE_MANAGE'
WHERE role.name IN ('ADMIN', 'Super Admin')
ON CONFLICT DO NOTHING;

COMMIT;
