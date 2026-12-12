CREATE INDEX IF NOT EXISTS idx_query_bank_status ON notification_schema.regulatory_queries(bank_id, status);
CREATE INDEX IF NOT EXISTS idx_query_assignee ON notification_schema.regulatory_queries(assigned_user_id, status);
CREATE INDEX IF NOT EXISTS idx_query_due_date ON notification_schema.regulatory_queries(due_date);
CREATE INDEX IF NOT EXISTS idx_query_response_query ON notification_schema.query_responses(query_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_query_history_query ON notification_schema.query_status_history(query_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_notification_recipient ON notification_schema.notifications(recipient_user_id, status);
