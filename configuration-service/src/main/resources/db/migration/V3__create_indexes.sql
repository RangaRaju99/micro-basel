CREATE INDEX IF NOT EXISTS idx_code_master_type ON configuration_schema.code_masters(code_type, status);
CREATE INDEX IF NOT EXISTS idx_configuration_module ON configuration_schema.system_configurations(module_id);
CREATE INDEX IF NOT EXISTS idx_configuration_history_config ON configuration_schema.configuration_history(configuration_id, changed_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_actor ON configuration_schema.audit_trails(actor_user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_module ON configuration_schema.audit_trails(module, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_entity ON configuration_schema.audit_trails(entity_name, entity_id);
