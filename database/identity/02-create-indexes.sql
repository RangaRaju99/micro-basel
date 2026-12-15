CREATE INDEX IF NOT EXISTS idx_users_status ON identity_schema.users(status);
CREATE INDEX IF NOT EXISTS idx_user_bank_access_bank ON identity_schema.user_bank_access(bank_id);
CREATE INDEX IF NOT EXISTS idx_sessions_user_status ON identity_schema.user_sessions(user_id, status);
CREATE INDEX IF NOT EXISTS idx_sessions_expiry ON identity_schema.user_sessions(expires_at);
CREATE INDEX IF NOT EXISTS idx_refresh_tokens_user ON identity_schema.refresh_tokens(user_id);
CREATE INDEX IF NOT EXISTS idx_password_history_user_date ON identity_schema.password_history(user_id, changed_at DESC);
CREATE INDEX IF NOT EXISTS idx_reset_tokens_user_expiry ON identity_schema.password_reset_tokens(user_id, expires_at);
CREATE INDEX IF NOT EXISTS idx_user_access_codes_user_purpose_state
ON identity_schema.user_access_codes(user_id, purpose, expires_at);
CREATE INDEX IF NOT EXISTS idx_user_access_codes_batch
ON identity_schema.user_access_codes(batch_id);
