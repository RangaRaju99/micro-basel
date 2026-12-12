CREATE TABLE IF NOT EXISTS configuration_schema.code_masters (
    id BIGSERIAL PRIMARY KEY, code_type VARCHAR(100) NOT NULL, code_value VARCHAR(100) NOT NULL,
    description VARCHAR(500), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(code_type, code_value)
);
CREATE TABLE IF NOT EXISTS configuration_schema.module_masters (
    id BIGSERIAL PRIMARY KEY, code VARCHAR(100) NOT NULL UNIQUE, name VARCHAR(200) NOT NULL,
    description VARCHAR(500), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS configuration_schema.system_configurations (
    id BIGSERIAL PRIMARY KEY, config_key VARCHAR(200) NOT NULL UNIQUE, config_value TEXT NOT NULL,
    module_id BIGINT REFERENCES configuration_schema.module_masters(id),
    description VARCHAR(500), status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE IF NOT EXISTS configuration_schema.configuration_history (
    id BIGSERIAL PRIMARY KEY, configuration_id BIGINT NOT NULL REFERENCES configuration_schema.system_configurations(id),
    old_value TEXT, new_value TEXT, changed_by VARCHAR(100) NOT NULL,
    changed_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS configuration_schema.audit_trails (
    id BIGSERIAL PRIMARY KEY, event_id UUID NOT NULL UNIQUE, actor_user_id BIGINT,
    bank_id BIGINT, module VARCHAR(100) NOT NULL, action VARCHAR(100) NOT NULL,
    entity_name VARCHAR(150) NOT NULL, entity_id VARCHAR(150) NOT NULL,
    old_value TEXT, new_value TEXT, trace_id VARCHAR(128), created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS configuration_schema.configuration_records (
    id BIGSERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, status VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE IF NOT EXISTS configuration_schema.regulatory_records (
    id BIGSERIAL PRIMARY KEY, resource_type VARCHAR(255) NOT NULL, operation VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL, created_by VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL, payload TEXT
);
