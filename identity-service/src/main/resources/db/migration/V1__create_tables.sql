CREATE TABLE IF NOT EXISTS identity_schema.users (
    id BIGSERIAL PRIMARY KEY, username VARCHAR(100) NOT NULL UNIQUE, email VARCHAR(255) NOT NULL UNIQUE,
    first_name VARCHAR(100), last_name VARCHAR(100), mobile_number VARCHAR(30),
    password_hash VARCHAR(255) NOT NULL, status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    failed_login_attempts INTEGER NOT NULL DEFAULT 0, account_locked BOOLEAN NOT NULL DEFAULT FALSE,
    password_changed_at TIMESTAMPTZ, password_expires_at TIMESTAMPTZ,
    last_login_at TIMESTAMPTZ, created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_user_status CHECK (status IN ('ACTIVE','INACTIVE','LOCKED','DISABLED'))
);
CREATE TABLE IF NOT EXISTS identity_schema.roles (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(100) NOT NULL UNIQUE, description VARCHAR(500),
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.permissions (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(150) NOT NULL,
    description VARCHAR(500), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE IF NOT EXISTS identity_schema.role_permissions (
    role_id BIGINT NOT NULL REFERENCES identity_schema.roles(id) ON DELETE CASCADE,
    permission_id BIGINT NOT NULL REFERENCES identity_schema.permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);
CREATE TABLE IF NOT EXISTS identity_schema.user_roles (
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES identity_schema.roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);
CREATE TABLE IF NOT EXISTS identity_schema.banks (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(30) NOT NULL UNIQUE, name VARCHAR(255) NOT NULL,
    country VARCHAR(100), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_bank_status CHECK (status IN ('ACTIVE','INACTIVE'))
);
CREATE TABLE IF NOT EXISTS identity_schema.user_bank_access (
    id BIGSERIAL PRIMARY KEY, user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    bank_id BIGINT NOT NULL REFERENCES identity_schema.banks(id) ON DELETE CASCADE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', granted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, bank_id)
);
CREATE TABLE IF NOT EXISTS identity_schema.user_sessions (
    id BIGSERIAL PRIMARY KEY, session_id UUID NOT NULL UNIQUE, user_id BIGINT NOT NULL REFERENCES identity_schema.users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, expires_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', logout_at TIMESTAMPTZ, revoked_at TIMESTAMPTZ,
    refresh_token_hash VARCHAR(64), metadata TEXT,
    CONSTRAINT chk_session_status CHECK (status IN ('ACTIVE','EXPIRED','REVOKED','LOGGED_OUT'))
);
CREATE TABLE IF NOT EXISTS identity_schema.refresh_tokens (
    id BIGSERIAL PRIMARY KEY, token_hash VARCHAR(64) NOT NULL UNIQUE,
    session_id UUID NOT NULL REFERENCES identity_schema.user_sessions(session_id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id), expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ, replaced_by_hash VARCHAR(64), created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.password_policies (
    id BIGSERIAL PRIMARY KEY, minimum_length INTEGER NOT NULL DEFAULT 12,
    maximum_length INTEGER NOT NULL DEFAULT 128, expiry_days INTEGER NOT NULL DEFAULT 90,
    lockout_attempts INTEGER NOT NULL DEFAULT 5, require_uppercase BOOLEAN NOT NULL DEFAULT TRUE,
    require_lowercase BOOLEAN NOT NULL DEFAULT TRUE, require_digit BOOLEAN NOT NULL DEFAULT TRUE,
    require_special BOOLEAN NOT NULL DEFAULT TRUE, history_count INTEGER NOT NULL DEFAULT 5,
    CONSTRAINT chk_password_policy CHECK (minimum_length > 0 AND maximum_length >= minimum_length)
);
CREATE TABLE IF NOT EXISTS identity_schema.password_history (
    id BIGSERIAL PRIMARY KEY, user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    password_hash VARCHAR(255) NOT NULL, changed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.password_reset_tokens (
    id BIGSERIAL PRIMARY KEY, token_hash VARCHAR(64) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    expires_at TIMESTAMPTZ NOT NULL, consumed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.user_access_codes (
    id BIGSERIAL PRIMARY KEY, batch_id UUID NOT NULL,
    user_id BIGINT NOT NULL REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    code_hash VARCHAR(60) NOT NULL, purpose VARCHAR(30) NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL, used_at TIMESTAMPTZ,
    failed_attempts INTEGER NOT NULL DEFAULT 0, revoked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT REFERENCES identity_schema.users(id) ON DELETE SET NULL,
    CONSTRAINT chk_user_access_code_purpose CHECK (purpose IN ('LOGIN','PASSWORD_RESET')),
    CONSTRAINT chk_user_access_code_failed_attempts CHECK (failed_attempts >= 0)
);
CREATE TABLE IF NOT EXISTS identity_schema.otp_attempt_rate_limits (
    subject_hash VARCHAR(64) NOT NULL,
    purpose VARCHAR(30) NOT NULL,
    window_started_at TIMESTAMPTZ NOT NULL,
    request_count INTEGER NOT NULL,
    PRIMARY KEY (subject_hash, purpose),
    CONSTRAINT chk_otp_rate_limit_purpose CHECK (purpose IN ('LOGIN','PASSWORD_RESET')),
    CONSTRAINT chk_otp_rate_limit_request_count CHECK (request_count > 0)
);
CREATE TABLE IF NOT EXISTS identity_schema.user_profiles (
    id BIGSERIAL PRIMARY KEY, user_id BIGINT NOT NULL UNIQUE REFERENCES identity_schema.users(id) ON DELETE CASCADE,
    display_name VARCHAR(200), timezone VARCHAR(100), locale VARCHAR(20), updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS identity_schema.identity_records (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, status VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE IF NOT EXISTS identity_schema.logins (
    id BIGSERIAL PRIMARY KEY
);
CREATE TABLE IF NOT EXISTS identity_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);
