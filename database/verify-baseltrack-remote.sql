-- Read-only verification for the current BaselTrack remote schema and development fixture.
-- Run the whole file against the intended database in Eclipse SQL Scrapbook.
-- Password hashes and credential secrets are deliberately never selected.
BEGIN TRANSACTION READ ONLY;

SELECT current_database() AS database_name,
       current_user AS connected_as,
       inet_server_addr()::text AS server_address,
       inet_server_port() AS server_port;

WITH expected_schemas(schema_name) AS (
    VALUES
        ('identity_schema'),
        ('configuration_schema'),
        ('ingestion_schema'),
        ('reconciliation_schema'),
        ('calculation_schema'),
        ('reporting_schema'),
        ('notification_schema')
)
SELECT expected.schema_name,
       CASE WHEN actual.nspname IS NULL THEN 'MISSING' ELSE 'PRESENT' END AS result
FROM expected_schemas AS expected
LEFT JOIN pg_namespace AS actual
       ON actual.nspname = expected.schema_name
ORDER BY expected.schema_name;

WITH expected_tables(schema_name, table_name) AS (
    VALUES
        ('calculation_schema', 'calculation_approvals'),
        ('calculation_schema', 'calculation_batches'),
        ('calculation_schema', 'calculation_batch_modules'),
        ('calculation_schema', 'calculation_history'),
        ('calculation_schema', 'calculation_results'),
        ('calculation_schema', 'calculation_runs'),
        ('calculation_schema', 'calculation_snapshots'),
        ('calculation_schema', 'capital_results'),
        ('calculation_schema', 'leverage_results'),
        ('calculation_schema', 'liquidity_results'),
        ('calculation_schema', 'regulatory_records'),
        ('calculation_schema', 'rwa_results'),
        ('configuration_schema', 'audit_trails'),
        ('configuration_schema', 'code_masters'),
        ('configuration_schema', 'configuration_history'),
        ('configuration_schema', 'configuration_records'),
        ('configuration_schema', 'module_masters'),
        ('configuration_schema', 'regulatory_records'),
        ('configuration_schema', 'system_configurations'),
        ('identity_schema', 'audit_outbox'),
        ('identity_schema', 'banks'),
        ('identity_schema', 'identity_records'),
        ('identity_schema', 'logins'),
        ('identity_schema', 'password_history'),
        ('identity_schema', 'password_policies'),
        ('identity_schema', 'password_reset_tokens'),
        ('identity_schema', 'permissions'),
        ('identity_schema', 'refresh_tokens'),
        ('identity_schema', 'regulatory_records'),
        ('identity_schema', 'roles'),
        ('identity_schema', 'role_permissions'),
        ('identity_schema', 'user_bank_access'),
        ('identity_schema', 'user_access_codes'),
        ('identity_schema', 'otp_attempt_rate_limits'),
        ('identity_schema', 'user_profiles'),
        ('identity_schema', 'user_roles'),
        ('identity_schema', 'user_sessions'),
        ('identity_schema', 'users'),
        ('ingestion_schema', 'data_feeds'),
        ('ingestion_schema', 'data_submissions'),
        ('ingestion_schema', 'ingestion_records'),
        ('ingestion_schema', 'ingestion_schedules'),
        ('ingestion_schema', 'ingestion_schedule_runs'),
        ('ingestion_schema', 'regulatory_records'),
        ('ingestion_schema', 'source_systems'),
        ('ingestion_schema', 'submission_errors'),
        ('notification_schema', 'notifications'),
        ('notification_schema', 'notification_records'),
        ('notification_schema', 'query_assignments'),
        ('notification_schema', 'query_attachments'),
        ('notification_schema', 'query_clarifications'),
        ('notification_schema', 'query_responses'),
        ('notification_schema', 'query_status_history'),
        ('notification_schema', 'regulatory_queries'),
        ('notification_schema', 'regulatory_records'),
        ('reconciliation_schema', 'approval_cases'),
        ('reconciliation_schema', 'business_exception_records'),
        ('reconciliation_schema', 'data_quality_files'),
        ('reconciliation_schema', 'exception_categories'),
        ('reconciliation_schema', 'investigation_cases'),
        ('reconciliation_schema', 'investigation_findings'),
        ('reconciliation_schema', 'reconciliation_records'),
        ('reconciliation_schema', 'reconciliation_results'),
        ('reconciliation_schema', 'reconciliation_runs'),
        ('reconciliation_schema', 'regulatory_records'),
        ('reconciliation_schema', 'root_cause_categories'),
        ('reconciliation_schema', 'validation_issues'),
        ('reconciliation_schema', 'validation_results'),
        ('reconciliation_schema', 'validation_rules'),
        ('reconciliation_schema', 'validation_runs'),
        ('reconciliation_schema', 'variance_analysis'),
        ('reporting_schema', 'regulatory_records'),
        ('reporting_schema', 'regulatory_reports'),
        ('reporting_schema', 'report_records'),
        ('reporting_schema', 'report_requests'),
        ('reporting_schema', 'report_templates'),
        ('reporting_schema', 'report_template_versions'),
        ('reporting_schema', 'supporting_documents'),
        ('reporting_schema', 'workflow_approval_history'),
        ('reporting_schema', 'workflow_assignments'),
        ('reporting_schema', 'workflow_assignment_history'),
        ('reporting_schema', 'workflow_instances'),
        ('reporting_schema', 'workflow_queries'),
        ('reporting_schema', 'workflow_query_history'),
        ('reporting_schema', 'workflow_stages')
)
SELECT expected.schema_name,
       expected.table_name,
       CASE WHEN actual.relname IS NULL THEN 'MISSING' ELSE 'PRESENT' END AS result
FROM expected_tables AS expected
LEFT JOIN pg_namespace AS namespace
       ON namespace.nspname = expected.schema_name
LEFT JOIN pg_class AS actual
       ON actual.relnamespace = namespace.oid
      AND actual.relname = expected.table_name
      AND actual.relkind IN ('r', 'p')
ORDER BY expected.schema_name, expected.table_name;

SELECT namespace.nspname AS table_schema, count(*) AS base_table_count
FROM pg_class AS relation
JOIN pg_namespace AS namespace ON namespace.oid = relation.relnamespace
WHERE namespace.nspname IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'reconciliation_schema', 'calculation_schema', 'reporting_schema',
    'notification_schema'
)
  AND relation.relkind IN ('r', 'p')
GROUP BY namespace.nspname
ORDER BY namespace.nspname;

-- Full current column inventory for comparison with the Java entity mappings.
SELECT namespace.nspname AS table_schema,
       relation.relname AS table_name,
       attribute.attnum AS ordinal_position,
       attribute.attname AS column_name,
       format_type(attribute.atttypid, attribute.atttypmod) AS data_type,
       NOT attribute.attnotnull AS is_nullable
FROM pg_attribute AS attribute
JOIN pg_class AS relation ON relation.oid = attribute.attrelid
JOIN pg_namespace AS namespace ON namespace.oid = relation.relnamespace
WHERE namespace.nspname IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'reconciliation_schema', 'calculation_schema', 'reporting_schema',
    'notification_schema'
)
  AND relation.relkind IN ('r', 'p')
  AND attribute.attnum > 0
  AND NOT attribute.attisdropped
ORDER BY namespace.nspname, relation.relname, attribute.attnum;

-- Critical columns added by authentication, calculation, reconciliation, and Reporting workflow changes.
WITH expected_columns(schema_name, table_name, column_name) AS (
    VALUES
        ('identity_schema', 'users', 'password_hash'),
        ('identity_schema', 'users', 'password_changed_at'),
        ('identity_schema', 'users', 'password_expires_at'),
        ('identity_schema', 'users', 'account_locked'),
        ('identity_schema', 'users', 'version'),
        ('identity_schema', 'user_sessions', 'session_id'),
        ('identity_schema', 'user_sessions', 'refresh_token_hash'),
        ('identity_schema', 'refresh_tokens', 'replaced_by_hash'),
        ('identity_schema', 'password_reset_tokens', 'consumed_at'),
        ('identity_schema', 'user_access_codes', 'batch_id'),
        ('identity_schema', 'user_access_codes', 'code_hash'),
        ('identity_schema', 'user_access_codes', 'purpose'),
        ('identity_schema', 'user_access_codes', 'expires_at'),
        ('identity_schema', 'user_access_codes', 'used_at'),
        ('identity_schema', 'user_access_codes', 'failed_attempts'),
        ('identity_schema', 'user_access_codes', 'revoked'),
        ('identity_schema', 'user_access_codes', 'created_by'),
        ('identity_schema', 'otp_attempt_rate_limits', 'subject_hash'),
        ('identity_schema', 'otp_attempt_rate_limits', 'purpose'),
        ('identity_schema', 'otp_attempt_rate_limits', 'window_started_at'),
        ('identity_schema', 'otp_attempt_rate_limits', 'request_count'),
        ('identity_schema', 'audit_outbox', 'attempt_count'),
        ('identity_schema', 'audit_outbox', 'next_attempt_at'),
        ('identity_schema', 'audit_outbox', 'claimed_at'),
        ('identity_schema', 'audit_outbox', 'delivered_at'),
        ('identity_schema', 'audit_outbox', 'last_error_code'),
        ('identity_schema', 'audit_outbox', 'payload'),
        ('calculation_schema', 'calculation_batches', 'bank_id'),
        ('calculation_schema', 'calculation_batches', 'reporting_period'),
        ('calculation_schema', 'calculation_batch_modules', 'batch_id'),
        ('calculation_schema', 'calculation_history', 'previous_status'),
        ('calculation_schema', 'calculation_history', 'new_status'),
        ('calculation_schema', 'calculation_history', 'correlation_id'),
        ('reconciliation_schema', 'investigation_cases', 'version'),
        ('reporting_schema', 'regulatory_reports', 'report_version'),
        ('reporting_schema', 'regulatory_reports', 'created_by_user_id'),
        ('reporting_schema', 'workflow_instances', 'report_version'),
        ('reporting_schema', 'workflow_instances', 'created_by_user_id'),
        ('reporting_schema', 'workflow_stages', 'workflow_id'),
        ('reporting_schema', 'workflow_stages', 'stage_code'),
        ('reporting_schema', 'workflow_assignments', 'workflow_stage_id'),
        ('reporting_schema', 'workflow_assignment_history', 'workflow_assignment_id'),
        ('reporting_schema', 'workflow_assignment_history', 'report_version'),
        ('reporting_schema', 'workflow_assignment_history', 'trace_id'),
        ('reporting_schema', 'workflow_approval_history', 'actor_user_id'),
        ('reporting_schema', 'workflow_approval_history', 'actor_type'),
        ('reporting_schema', 'workflow_approval_history', 'outcome'),
        ('reporting_schema', 'workflow_approval_history', 'report_version'),
        ('reporting_schema', 'workflow_approval_history', 'trace_id'),
        ('reporting_schema', 'workflow_queries', 'report_version'),
        ('reporting_schema', 'workflow_queries', 'query_text'),
        ('reporting_schema', 'workflow_query_history', 'report_version'),
        ('reporting_schema', 'workflow_query_history', 'outcome'),
        ('reporting_schema', 'workflow_query_history', 'trace_id')
)
SELECT expected.schema_name,
       expected.table_name,
       expected.column_name,
       CASE WHEN actual.attname IS NULL THEN 'MISSING' ELSE 'PRESENT' END AS result
FROM expected_columns AS expected
LEFT JOIN pg_namespace AS namespace
       ON namespace.nspname = expected.schema_name
LEFT JOIN pg_class AS relation
       ON relation.relnamespace = namespace.oid
      AND relation.relname = expected.table_name
      AND relation.relkind IN ('r', 'p')
LEFT JOIN pg_attribute AS actual
       ON actual.attrelid = relation.oid
      AND actual.attname = expected.column_name
      AND actual.attnum > 0
      AND NOT actual.attisdropped
ORDER BY expected.schema_name, expected.table_name, expected.column_name;

WITH expected_column_counts(schema_name, table_name, expected_count) AS (
    VALUES
        ('calculation_schema', 'calculation_approvals', 10),
        ('calculation_schema', 'calculation_batch_modules', 9),
        ('calculation_schema', 'calculation_batches', 12),
        ('calculation_schema', 'calculation_history', 12),
        ('calculation_schema', 'calculation_results', 12),
        ('calculation_schema', 'calculation_runs', 17),
        ('calculation_schema', 'calculation_snapshots', 9),
        ('calculation_schema', 'capital_results', 10),
        ('calculation_schema', 'leverage_results', 9),
        ('calculation_schema', 'liquidity_results', 9),
        ('calculation_schema', 'regulatory_records', 9),
        ('calculation_schema', 'rwa_results', 9),
        ('configuration_schema', 'audit_trails', 15),
        ('configuration_schema', 'code_masters', 9),
        ('configuration_schema', 'configuration_history', 10),
        ('configuration_schema', 'configuration_records', 7),
        ('configuration_schema', 'module_masters', 9),
        ('configuration_schema', 'regulatory_records', 9),
        ('configuration_schema', 'system_configurations', 11),
        ('identity_schema', 'audit_outbox', 19),
        ('identity_schema', 'banks', 9),
        ('identity_schema', 'identity_records', 7),
        ('identity_schema', 'logins', 5),
        ('identity_schema', 'password_history', 8),
        ('identity_schema', 'password_policies', 14),
        ('identity_schema', 'password_reset_tokens', 9),
        ('identity_schema', 'user_access_codes', 14),
        ('identity_schema', 'otp_attempt_rate_limits', 8),
        ('identity_schema', 'permissions', 9),
        ('identity_schema', 'refresh_tokens', 11),
        ('identity_schema', 'regulatory_records', 9),
        ('identity_schema', 'role_permissions', 6),
        ('identity_schema', 'roles', 8),
        ('identity_schema', 'user_bank_access', 9),
        ('identity_schema', 'user_profiles', 9),
        ('identity_schema', 'user_roles', 6),
        ('identity_schema', 'user_sessions', 13),
        ('identity_schema', 'users', 18),
        ('ingestion_schema', 'data_feeds', 11),
        ('ingestion_schema', 'data_submissions', 19),
        ('ingestion_schema', 'ingestion_records', 7),
        ('ingestion_schema', 'ingestion_schedule_runs', 11),
        ('ingestion_schema', 'ingestion_schedules', 10),
        ('ingestion_schema', 'regulatory_records', 9),
        ('ingestion_schema', 'source_systems', 9),
        ('ingestion_schema', 'submission_errors', 10),
        ('notification_schema', 'notification_records', 7),
        ('notification_schema', 'notifications', 13),
        ('notification_schema', 'query_assignments', 11),
        ('notification_schema', 'query_attachments', 13),
        ('notification_schema', 'query_clarifications', 12),
        ('notification_schema', 'query_responses', 8),
        ('notification_schema', 'query_status_history', 10),
        ('notification_schema', 'regulatory_queries', 16),
        ('notification_schema', 'regulatory_records', 9),
        ('reconciliation_schema', 'approval_cases', 11),
        ('reconciliation_schema', 'business_exception_records', 10),
        ('reconciliation_schema', 'data_quality_files', 10),
        ('reconciliation_schema', 'exception_categories', 8),
        ('reconciliation_schema', 'investigation_cases', 11),
        ('reconciliation_schema', 'investigation_findings', 8),
        ('reconciliation_schema', 'reconciliation_records', 7),
        ('reconciliation_schema', 'reconciliation_results', 11),
        ('reconciliation_schema', 'reconciliation_runs', 12),
        ('reconciliation_schema', 'regulatory_records', 9),
        ('reconciliation_schema', 'root_cause_categories', 8),
        ('reconciliation_schema', 'validation_issues', 12),
        ('reconciliation_schema', 'validation_results', 10),
        ('reconciliation_schema', 'validation_rules', 10),
        ('reconciliation_schema', 'validation_runs', 11),
        ('reconciliation_schema', 'variance_analysis', 10),
        ('reporting_schema', 'regulatory_records', 9),
        ('reporting_schema', 'regulatory_reports', 17),
        ('reporting_schema', 'report_records', 7),
        ('reporting_schema', 'report_requests', 13),
        ('reporting_schema', 'report_template_versions', 9),
        ('reporting_schema', 'report_templates', 10),
        ('reporting_schema', 'supporting_documents', 14),
        ('reporting_schema', 'workflow_approval_history', 13),
        ('reporting_schema', 'workflow_assignment_history', 12),
        ('reporting_schema', 'workflow_assignments', 10),
        ('reporting_schema', 'workflow_instances', 10),
        ('reporting_schema', 'workflow_queries', 15),
        ('reporting_schema', 'workflow_query_history', 12),
        ('reporting_schema', 'workflow_stages', 9)
),
actual_column_counts AS (
    SELECT namespace.nspname AS table_schema,
           relation.relname AS table_name,
           COUNT(*) AS actual_count
    FROM pg_attribute AS attribute
    JOIN pg_class AS relation ON relation.oid = attribute.attrelid
    JOIN pg_namespace AS namespace ON namespace.oid = relation.relnamespace
    WHERE namespace.nspname IN (
        'identity_schema', 'configuration_schema', 'ingestion_schema',
        'reconciliation_schema', 'calculation_schema', 'reporting_schema',
        'notification_schema'
    )
      AND relation.relkind IN ('r', 'p')
      AND attribute.attnum > 0
      AND NOT attribute.attisdropped
    GROUP BY namespace.nspname, relation.relname
)
SELECT expected.schema_name,
       expected.table_name,
       expected.expected_count,
       COALESCE(actual.actual_count, 0) AS actual_count,
       CASE
           WHEN COALESCE(actual.actual_count, 0) = expected.expected_count THEN 'MATCH'
           ELSE 'MISMATCH'
       END AS result
FROM expected_column_counts AS expected
LEFT JOIN actual_column_counts AS actual
       ON actual.table_schema = expected.schema_name
      AND actual.table_name = expected.table_name
ORDER BY expected.schema_name, expected.table_name;

-- Required auditing columns for all 85 mapped persistence entities.
WITH expected_audited_entities(schema_name, table_name) AS (
    VALUES
        ('calculation_schema', 'calculation_approvals'),
        ('calculation_schema', 'calculation_batch_modules'),
        ('calculation_schema', 'calculation_batches'),
        ('calculation_schema', 'calculation_history'),
        ('calculation_schema', 'calculation_results'),
        ('calculation_schema', 'calculation_runs'),
        ('calculation_schema', 'calculation_snapshots'),
        ('calculation_schema', 'capital_results'),
        ('calculation_schema', 'leverage_results'),
        ('calculation_schema', 'liquidity_results'),
        ('calculation_schema', 'regulatory_records'),
        ('calculation_schema', 'rwa_results'),
        ('configuration_schema', 'audit_trails'),
        ('configuration_schema', 'code_masters'),
        ('configuration_schema', 'configuration_history'),
        ('configuration_schema', 'configuration_records'),
        ('configuration_schema', 'module_masters'),
        ('configuration_schema', 'regulatory_records'),
        ('configuration_schema', 'system_configurations'),
        ('identity_schema', 'audit_outbox'),
        ('identity_schema', 'banks'),
        ('identity_schema', 'identity_records'),
        ('identity_schema', 'logins'),
        ('identity_schema', 'otp_attempt_rate_limits'),
        ('identity_schema', 'password_history'),
        ('identity_schema', 'password_policies'),
        ('identity_schema', 'password_reset_tokens'),
        ('identity_schema', 'permissions'),
        ('identity_schema', 'refresh_tokens'),
        ('identity_schema', 'regulatory_records'),
        ('identity_schema', 'role_permissions'),
        ('identity_schema', 'roles'),
        ('identity_schema', 'user_access_codes'),
        ('identity_schema', 'user_bank_access'),
        ('identity_schema', 'user_profiles'),
        ('identity_schema', 'user_roles'),
        ('identity_schema', 'user_sessions'),
        ('identity_schema', 'users'),
        ('ingestion_schema', 'data_feeds'),
        ('ingestion_schema', 'data_submissions'),
        ('ingestion_schema', 'ingestion_records'),
        ('ingestion_schema', 'ingestion_schedule_runs'),
        ('ingestion_schema', 'ingestion_schedules'),
        ('ingestion_schema', 'regulatory_records'),
        ('ingestion_schema', 'source_systems'),
        ('ingestion_schema', 'submission_errors'),
        ('notification_schema', 'notification_records'),
        ('notification_schema', 'notifications'),
        ('notification_schema', 'query_assignments'),
        ('notification_schema', 'query_attachments'),
        ('notification_schema', 'query_clarifications'),
        ('notification_schema', 'query_responses'),
        ('notification_schema', 'query_status_history'),
        ('notification_schema', 'regulatory_queries'),
        ('notification_schema', 'regulatory_records'),
        ('reconciliation_schema', 'approval_cases'),
        ('reconciliation_schema', 'business_exception_records'),
        ('reconciliation_schema', 'data_quality_files'),
        ('reconciliation_schema', 'exception_categories'),
        ('reconciliation_schema', 'investigation_cases'),
        ('reconciliation_schema', 'investigation_findings'),
        ('reconciliation_schema', 'reconciliation_records'),
        ('reconciliation_schema', 'reconciliation_results'),
        ('reconciliation_schema', 'reconciliation_runs'),
        ('reconciliation_schema', 'regulatory_records'),
        ('reconciliation_schema', 'root_cause_categories'),
        ('reconciliation_schema', 'validation_issues'),
        ('reconciliation_schema', 'validation_results'),
        ('reconciliation_schema', 'validation_rules'),
        ('reconciliation_schema', 'validation_runs'),
        ('reconciliation_schema', 'variance_analysis'),
        ('reporting_schema', 'regulatory_records'),
        ('reporting_schema', 'regulatory_reports'),
        ('reporting_schema', 'report_records'),
        ('reporting_schema', 'report_requests'),
        ('reporting_schema', 'report_template_versions'),
        ('reporting_schema', 'report_templates'),
        ('reporting_schema', 'supporting_documents'),
        ('reporting_schema', 'workflow_approval_history'),
        ('reporting_schema', 'workflow_assignment_history'),
        ('reporting_schema', 'workflow_assignments'),
        ('reporting_schema', 'workflow_instances'),
        ('reporting_schema', 'workflow_queries'),
        ('reporting_schema', 'workflow_query_history'),
        ('reporting_schema', 'workflow_stages')
), expected_audit_columns AS (
    SELECT entity.schema_name, entity.table_name, required.column_name
    FROM expected_audited_entities AS entity
    CROSS JOIN (
        VALUES ('created_at'), ('updated_at'), ('created_by'), ('updated_by')
    ) AS required(column_name)
    UNION ALL
    SELECT override.schema_name, override.table_name, 'audit_created_by'
    FROM (
        VALUES
            ('calculation_schema', 'calculation_batches'),
            ('calculation_schema', 'calculation_snapshots'),
            ('identity_schema', 'user_access_codes')
    ) AS override(schema_name, table_name)
)
SELECT expected.schema_name,
       expected.table_name,
       expected.column_name,
       CASE WHEN actual.attname IS NULL THEN 'MISSING' ELSE 'PRESENT' END AS result
FROM expected_audit_columns AS expected
LEFT JOIN pg_namespace AS namespace
       ON namespace.nspname = expected.schema_name
LEFT JOIN pg_class AS relation
       ON relation.relnamespace = namespace.oid
      AND relation.relname = expected.table_name
      AND relation.relkind IN ('r', 'p')
LEFT JOIN pg_attribute AS actual
       ON actual.attrelid = relation.oid
      AND actual.attname = expected.column_name
      AND actual.attnum > 0
      AND NOT actual.attisdropped
ORDER BY expected.schema_name, expected.table_name, expected.column_name;

-- All current indexes, including the workflow uniqueness indexes.
SELECT schemaname AS schema_name, tablename AS table_name, indexname AS index_name, indexdef
FROM pg_indexes
WHERE schemaname IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'reconciliation_schema', 'calculation_schema', 'reporting_schema',
    'notification_schema'
)
ORDER BY schemaname, tablename, indexname;

WITH expected_indexes(schema_name, index_name, table_name) AS (
    VALUES
        ('identity_schema', 'idx_audit_outbox_pending', 'audit_outbox'),
        ('identity_schema', 'idx_refresh_token_session', 'refresh_tokens'),
        ('identity_schema', 'idx_reset_token_pending', 'password_reset_tokens'),
        ('identity_schema', 'idx_user_access_codes_user_purpose_state', 'user_access_codes'),
        ('identity_schema', 'idx_user_access_codes_batch', 'user_access_codes'),
        ('calculation_schema', 'idx_calculation_batch_bank_period', 'calculation_batches'),
        ('calculation_schema', 'idx_calculation_batch_modules_batch', 'calculation_batch_modules'),
        ('reconciliation_schema', 'idx_approval_case_investigation_unique', 'approval_cases'),
        ('reconciliation_schema', 'idx_business_exception_bank_status', 'business_exception_records'),
        ('reconciliation_schema', 'idx_investigation_exception_status', 'investigation_cases'),
        ('identity_schema', 'idx_users_status', 'users'),
        ('identity_schema', 'idx_user_bank_access_bank', 'user_bank_access'),
        ('identity_schema', 'idx_sessions_user_status', 'user_sessions'),
        ('identity_schema', 'idx_sessions_expiry', 'user_sessions'),
        ('identity_schema', 'idx_refresh_tokens_user', 'refresh_tokens'),
        ('identity_schema', 'idx_password_history_user_date', 'password_history'),
        ('identity_schema', 'idx_reset_tokens_user_expiry', 'password_reset_tokens'),
        ('configuration_schema', 'idx_code_master_type', 'code_masters'),
        ('configuration_schema', 'idx_configuration_module', 'system_configurations'),
        ('configuration_schema', 'idx_configuration_history_config', 'configuration_history'),
        ('configuration_schema', 'idx_audit_actor', 'audit_trails'),
        ('configuration_schema', 'idx_audit_module', 'audit_trails'),
        ('configuration_schema', 'idx_audit_entity', 'audit_trails'),
        ('ingestion_schema', 'idx_data_feed_source', 'data_feeds'),
        ('ingestion_schema', 'idx_schedule_feed_status', 'ingestion_schedules'),
        ('ingestion_schema', 'idx_schedule_run_status', 'ingestion_schedule_runs'),
        ('ingestion_schema', 'idx_submission_bank_period', 'data_submissions'),
        ('ingestion_schema', 'idx_submission_status', 'data_submissions'),
        ('ingestion_schema', 'idx_submission_errors_submission', 'submission_errors'),
        ('reconciliation_schema', 'idx_validation_run_file', 'validation_runs'),
        ('reconciliation_schema', 'idx_dq_file_bank_created', 'data_quality_files'),
        ('reconciliation_schema', 'idx_validation_result_run', 'validation_results'),
        ('reconciliation_schema', 'idx_validation_issue_status', 'validation_issues'),
        ('reconciliation_schema', 'idx_reconciliation_bank_period', 'reconciliation_runs'),
        ('reconciliation_schema', 'idx_reconciliation_result_run', 'reconciliation_results'),
        ('reconciliation_schema', 'idx_exception_status', 'business_exception_records'),
        ('reconciliation_schema', 'idx_investigation_status', 'investigation_cases'),
        ('reconciliation_schema', 'idx_approval_status', 'approval_cases'),
        ('calculation_schema', 'idx_calculation_bank_period', 'calculation_runs'),
        ('calculation_schema', 'idx_calculation_type_status', 'calculation_runs'),
        ('calculation_schema', 'idx_calculation_result_run', 'calculation_results'),
        ('calculation_schema', 'idx_calculation_history_run', 'calculation_history'),
        ('calculation_schema', 'idx_calculation_approval_run', 'calculation_approvals'),
        ('reporting_schema', 'idx_report_request_bank_period', 'report_requests'),
        ('reporting_schema', 'idx_report_request_bank_status', 'report_requests'),
        ('reporting_schema', 'idx_report_request_bank_created', 'report_requests'),
        ('reporting_schema', 'idx_report_template_type', 'report_templates'),
        ('reporting_schema', 'idx_regulatory_report_bank_period', 'regulatory_reports'),
        ('reporting_schema', 'idx_regulatory_report_bank_approval', 'regulatory_reports'),
        ('reporting_schema', 'idx_regulatory_report_bank_submission', 'regulatory_reports'),
        ('reporting_schema', 'idx_regulatory_report_bank_created', 'regulatory_reports'),
        ('reporting_schema', 'idx_regulatory_report_status', 'regulatory_reports'),
        ('reporting_schema', 'idx_workflow_report_version', 'workflow_instances'),
        ('reporting_schema', 'idx_workflow_query_version_status', 'workflow_queries'),
        ('reporting_schema', 'idx_workflow_query_history_query_created', 'workflow_query_history'),
        ('reporting_schema', 'idx_workflow_assignment_stage', 'workflow_assignments'),
        ('reporting_schema', 'idx_workflow_assignment_history_assignment_created', 'workflow_assignment_history'),
        ('reporting_schema', 'idx_workflow_approval_stage_version', 'workflow_approval_history'),
        ('reporting_schema', 'uq_workflow_approval_stage_version', 'workflow_approval_history'),
        ('reporting_schema', 'uq_workflow_internal_submission_stage_version', 'workflow_approval_history'),
        ('reporting_schema', 'uq_workflow_system_gate_stage_version', 'workflow_approval_history'),
        ('reporting_schema', 'idx_supporting_document_report', 'supporting_documents'),
        ('reporting_schema', 'idx_workflow_assignment_status', 'workflow_assignments'),
        ('notification_schema', 'idx_query_bank_status', 'regulatory_queries'),
        ('notification_schema', 'idx_query_assignee', 'regulatory_queries'),
        ('notification_schema', 'idx_query_due_date', 'regulatory_queries'),
        ('notification_schema', 'idx_query_response_query', 'query_responses'),
        ('notification_schema', 'idx_query_history_query', 'query_status_history'),
        ('notification_schema', 'idx_notification_recipient', 'notifications')
)
SELECT expected.schema_name,
       expected.index_name,
       expected.table_name,
       actual.indexdef AS actual_definition,
       actual_index.indisunique AS actual_is_unique,
       CASE
           WHEN index_relation.oid IS NULL
             OR table_relation.oid IS NULL
             OR actual_index.indisvalid IS NOT TRUE
             OR actual_index.indisready IS NOT TRUE
             OR actual_index.indisunique IS DISTINCT FROM (
                 expected.index_name IN (
                     'idx_approval_case_investigation_unique',
                     'uq_workflow_approval_stage_version',
                     'uq_workflow_internal_submission_stage_version',
                     'uq_workflow_system_gate_stage_version'
                 )
             )
             OR actual.tablename IS DISTINCT FROM expected.table_name
           THEN 'MISSING OR MISCONFIGURED'
           ELSE 'PRESENT'
       END AS result
FROM expected_indexes AS expected
LEFT JOIN pg_namespace AS index_namespace
       ON index_namespace.nspname = expected.schema_name
LEFT JOIN pg_class AS index_relation
       ON index_relation.relnamespace = index_namespace.oid
      AND index_relation.relname = expected.index_name
      AND index_relation.relkind = 'i'
LEFT JOIN pg_index AS actual_index
       ON actual_index.indexrelid = index_relation.oid
LEFT JOIN pg_class AS table_relation
       ON table_relation.relnamespace = index_namespace.oid
      AND table_relation.relname = expected.table_name
      AND table_relation.relkind IN ('r', 'p')
LEFT JOIN pg_indexes AS actual
       ON actual.schemaname = expected.schema_name
      AND actual.indexname = expected.index_name
ORDER BY expected.schema_name, expected.index_name;

-- All current primary-key, foreign-key, unique, check, and exclusion constraints.
SELECT namespace.nspname AS schema_name,
       relation.relname AS table_name,
       constraint_record.conname AS constraint_name,
       constraint_record.contype AS constraint_type,
       pg_get_constraintdef(constraint_record.oid) AS definition
FROM pg_constraint AS constraint_record
JOIN pg_class AS relation ON relation.oid = constraint_record.conrelid
JOIN pg_namespace AS namespace ON namespace.oid = relation.relnamespace
WHERE namespace.nspname IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'reconciliation_schema', 'calculation_schema', 'reporting_schema',
    'notification_schema'
)
ORDER BY namespace.nspname, relation.relname, constraint_record.conname;

WITH expected_constraints(schema_name, table_name, constraint_name) AS (
    VALUES
        ('identity_schema', 'users', 'chk_user_status'),
        ('identity_schema', 'banks', 'chk_bank_status'),
        ('identity_schema', 'user_sessions', 'chk_session_status'),
        ('identity_schema', 'user_access_codes', 'chk_user_access_code_purpose'),
        ('identity_schema', 'user_access_codes', 'chk_user_access_code_failed_attempts'),
        ('identity_schema', 'otp_attempt_rate_limits', 'chk_otp_rate_limit_purpose'),
        ('identity_schema', 'otp_attempt_rate_limits', 'chk_otp_rate_limit_request_count'),
        ('identity_schema', 'password_policies', 'chk_password_policy'),
        ('calculation_schema', 'calculation_batch_modules', 'uq_calculation_batch_module')
)
SELECT expected.schema_name,
       expected.table_name,
       expected.constraint_name,
       CASE WHEN actual.conname IS NULL THEN 'MISSING' ELSE 'PRESENT' END AS result
FROM expected_constraints AS expected
LEFT JOIN pg_namespace AS namespace
       ON namespace.nspname = expected.schema_name
LEFT JOIN pg_class AS relation
       ON relation.relnamespace = namespace.oid
      AND relation.relname = expected.table_name
LEFT JOIN pg_constraint AS actual
       ON actual.conrelid = relation.oid
      AND actual.conname = expected.constraint_name
ORDER BY expected.schema_name, expected.table_name, expected.constraint_name;

SELECT namespace.nspname AS schema_name,
       relation.relname AS table_name,
       CASE
           WHEN EXISTS (
               SELECT 1
               FROM pg_constraint AS primary_key
               WHERE primary_key.conrelid = relation.oid
                 AND primary_key.contype = 'p'
           )
           THEN 'PRESENT'
           ELSE 'MISSING'
       END AS primary_key_result
FROM pg_class AS relation
JOIN pg_namespace AS namespace ON namespace.oid = relation.relnamespace
WHERE namespace.nspname IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'reconciliation_schema', 'calculation_schema', 'reporting_schema',
    'notification_schema'
)
  AND relation.relkind IN ('r', 'p')
ORDER BY namespace.nspname, relation.relname;

WITH expected_unique_constraints(schema_name, table_name, definition) AS (
    VALUES
        ('identity_schema', 'users', 'UNIQUE (username)'),
        ('identity_schema', 'users', 'UNIQUE (email)'),
        ('identity_schema', 'roles', 'UNIQUE (name)'),
        ('identity_schema', 'permissions', 'UNIQUE (code)'),
        ('identity_schema', 'banks', 'UNIQUE (code)'),
        ('identity_schema', 'user_sessions', 'UNIQUE (session_id)'),
        ('identity_schema', 'refresh_tokens', 'UNIQUE (token_hash)'),
        ('identity_schema', 'password_reset_tokens', 'UNIQUE (token_hash)'),
        ('identity_schema', 'audit_outbox', 'UNIQUE (event_id)'),
        ('identity_schema', 'user_profiles', 'UNIQUE (user_id)'),
        ('identity_schema', 'user_bank_access', 'UNIQUE (user_id, bank_id)'),
        ('configuration_schema', 'code_masters', 'UNIQUE (code_type, code_value)'),
        ('reporting_schema', 'report_templates', 'UNIQUE (code)'),
        ('reporting_schema', 'report_template_versions', 'UNIQUE (template_id, version)'),
        ('reporting_schema', 'workflow_stages', 'UNIQUE (workflow_id, stage_code)'),
        ('calculation_schema', 'calculation_batch_modules', 'UNIQUE (batch_id, module_type)')
)
SELECT expected.schema_name,
       expected.table_name,
       expected.definition AS expected_definition,
       CASE
           WHEN EXISTS (
               SELECT 1
               FROM pg_constraint AS unique_constraint
               JOIN pg_class AS relation
                 ON relation.oid = unique_constraint.conrelid
               JOIN pg_namespace AS namespace
                 ON namespace.oid = relation.relnamespace
               WHERE namespace.nspname = expected.schema_name
                 AND relation.relname = expected.table_name
                 AND unique_constraint.contype = 'u'
                 AND regexp_replace(
                     pg_get_constraintdef(unique_constraint.oid),
                     '[[:space:]]+',
                     ' ',
                     'g'
                 ) = expected.definition
           )
           THEN 'PRESENT'
           ELSE 'MISSING'
       END AS result
FROM expected_unique_constraints AS expected
ORDER BY expected.schema_name, expected.table_name, expected.definition;

WITH expected_foreign_keys(
    schema_name,
    table_name,
    column_name,
    referenced_schema,
    referenced_table,
    referenced_column
) AS (
    VALUES
        ('calculation_schema', 'calculation_approvals', 'calculation_run_id', 'calculation_schema', 'calculation_runs', 'id'),
        ('calculation_schema', 'calculation_batch_modules', 'batch_id', 'calculation_schema', 'calculation_batches', 'id'),
        ('calculation_schema', 'calculation_history', 'calculation_run_id', 'calculation_schema', 'calculation_runs', 'id'),
        ('calculation_schema', 'calculation_results', 'calculation_run_id', 'calculation_schema', 'calculation_runs', 'id'),
        ('calculation_schema', 'calculation_snapshots', 'calculation_run_id', 'calculation_schema', 'calculation_runs', 'id'),
        ('calculation_schema', 'capital_results', 'calculation_run_id', 'calculation_schema', 'calculation_runs', 'id'),
        ('calculation_schema', 'leverage_results', 'calculation_run_id', 'calculation_schema', 'calculation_runs', 'id'),
        ('calculation_schema', 'liquidity_results', 'calculation_run_id', 'calculation_schema', 'calculation_runs', 'id'),
        ('calculation_schema', 'rwa_results', 'calculation_run_id', 'calculation_schema', 'calculation_runs', 'id'),
        ('configuration_schema', 'configuration_history', 'configuration_id', 'configuration_schema', 'system_configurations', 'id'),
        ('configuration_schema', 'system_configurations', 'module_id', 'configuration_schema', 'module_masters', 'id'),
        ('identity_schema', 'password_history', 'user_id', 'identity_schema', 'users', 'id'),
        ('identity_schema', 'password_reset_tokens', 'user_id', 'identity_schema', 'users', 'id'),
        ('identity_schema', 'user_access_codes', 'user_id', 'identity_schema', 'users', 'id'),
        ('identity_schema', 'user_access_codes', 'created_by', 'identity_schema', 'users', 'id'),
        ('identity_schema', 'refresh_tokens', 'session_id', 'identity_schema', 'user_sessions', 'session_id'),
        ('identity_schema', 'refresh_tokens', 'user_id', 'identity_schema', 'users', 'id'),
        ('identity_schema', 'role_permissions', 'permission_id', 'identity_schema', 'permissions', 'id'),
        ('identity_schema', 'role_permissions', 'role_id', 'identity_schema', 'roles', 'id'),
        ('identity_schema', 'user_bank_access', 'bank_id', 'identity_schema', 'banks', 'id'),
        ('identity_schema', 'user_bank_access', 'user_id', 'identity_schema', 'users', 'id'),
        ('identity_schema', 'user_profiles', 'user_id', 'identity_schema', 'users', 'id'),
        ('identity_schema', 'user_roles', 'role_id', 'identity_schema', 'roles', 'id'),
        ('identity_schema', 'user_roles', 'user_id', 'identity_schema', 'users', 'id'),
        ('identity_schema', 'user_sessions', 'user_id', 'identity_schema', 'users', 'id'),
        ('ingestion_schema', 'data_feeds', 'source_system_id', 'ingestion_schema', 'source_systems', 'id'),
        ('ingestion_schema', 'data_submissions', 'data_feed_id', 'ingestion_schema', 'data_feeds', 'id'),
        ('ingestion_schema', 'ingestion_schedule_runs', 'schedule_id', 'ingestion_schema', 'ingestion_schedules', 'id'),
        ('ingestion_schema', 'ingestion_schedules', 'data_feed_id', 'ingestion_schema', 'data_feeds', 'id'),
        ('ingestion_schema', 'submission_errors', 'submission_id', 'ingestion_schema', 'data_submissions', 'id'),
        ('notification_schema', 'query_assignments', 'query_id', 'notification_schema', 'regulatory_queries', 'id'),
        ('notification_schema', 'query_attachments', 'query_id', 'notification_schema', 'regulatory_queries', 'id'),
        ('notification_schema', 'query_clarifications', 'query_id', 'notification_schema', 'regulatory_queries', 'id'),
        ('notification_schema', 'query_responses', 'query_id', 'notification_schema', 'regulatory_queries', 'id'),
        ('notification_schema', 'query_status_history', 'query_id', 'notification_schema', 'regulatory_queries', 'id'),
        ('reconciliation_schema', 'approval_cases', 'investigation_id', 'reconciliation_schema', 'investigation_cases', 'id'),
        ('reconciliation_schema', 'business_exception_records', 'category_id', 'reconciliation_schema', 'exception_categories', 'id'),
        ('reconciliation_schema', 'business_exception_records', 'root_cause_id', 'reconciliation_schema', 'root_cause_categories', 'id'),
        ('reconciliation_schema', 'investigation_cases', 'exception_id', 'reconciliation_schema', 'business_exception_records', 'id'),
        ('reconciliation_schema', 'investigation_findings', 'investigation_id', 'reconciliation_schema', 'investigation_cases', 'id'),
        ('reconciliation_schema', 'reconciliation_results', 'reconciliation_run_id', 'reconciliation_schema', 'reconciliation_runs', 'id'),
        ('reconciliation_schema', 'validation_issues', 'validation_run_id', 'reconciliation_schema', 'validation_runs', 'id'),
        ('reconciliation_schema', 'validation_results', 'rule_id', 'reconciliation_schema', 'validation_rules', 'id'),
        ('reconciliation_schema', 'validation_results', 'validation_run_id', 'reconciliation_schema', 'validation_runs', 'id'),
        ('reconciliation_schema', 'validation_runs', 'data_quality_file_id', 'reconciliation_schema', 'data_quality_files', 'id'),
        ('reconciliation_schema', 'variance_analysis', 'reconciliation_run_id', 'reconciliation_schema', 'reconciliation_runs', 'id'),
        ('reporting_schema', 'regulatory_reports', 'report_request_id', 'reporting_schema', 'report_requests', 'id'),
        ('reporting_schema', 'regulatory_reports', 'template_version_id', 'reporting_schema', 'report_template_versions', 'id'),
        ('reporting_schema', 'report_template_versions', 'template_id', 'reporting_schema', 'report_templates', 'id'),
        ('reporting_schema', 'supporting_documents', 'report_id', 'reporting_schema', 'regulatory_reports', 'id'),
        ('reporting_schema', 'workflow_approval_history', 'workflow_stage_id', 'reporting_schema', 'workflow_stages', 'id'),
        ('reporting_schema', 'workflow_assignment_history', 'workflow_assignment_id', 'reporting_schema', 'workflow_assignments', 'id'),
        ('reporting_schema', 'workflow_assignments', 'workflow_stage_id', 'reporting_schema', 'workflow_stages', 'id'),
        ('reporting_schema', 'workflow_instances', 'report_id', 'reporting_schema', 'regulatory_reports', 'id'),
        ('reporting_schema', 'workflow_queries', 'workflow_id', 'reporting_schema', 'workflow_instances', 'id'),
        ('reporting_schema', 'workflow_query_history', 'query_id', 'reporting_schema', 'workflow_queries', 'id'),
        ('reporting_schema', 'workflow_stages', 'workflow_id', 'reporting_schema', 'workflow_instances', 'id')
)
SELECT expected.schema_name,
       expected.table_name,
       expected.column_name,
       expected.referenced_schema,
       expected.referenced_table,
       expected.referenced_column,
       CASE
           WHEN EXISTS (
               SELECT 1
               FROM pg_constraint AS foreign_key
               WHERE foreign_key.contype = 'f'
                 AND foreign_key.conrelid = to_regclass(
                     format('%I.%I', expected.schema_name, expected.table_name)
                 )
                 AND foreign_key.confrelid = to_regclass(
                     format('%I.%I', expected.referenced_schema, expected.referenced_table)
                 )
                 AND ARRAY(
                     SELECT attribute.attname::text
                     FROM unnest(foreign_key.conkey) WITH ORDINALITY AS key_column(attnum, ordinality)
                     JOIN pg_attribute AS attribute
                       ON attribute.attrelid = foreign_key.conrelid
                      AND attribute.attnum = key_column.attnum
                     ORDER BY key_column.ordinality
                 ) = ARRAY[expected.column_name]::text[]
                 AND ARRAY(
                     SELECT attribute.attname::text
                     FROM unnest(foreign_key.confkey) WITH ORDINALITY AS key_column(attnum, ordinality)
                     JOIN pg_attribute AS attribute
                       ON attribute.attrelid = foreign_key.confrelid
                      AND attribute.attnum = key_column.attnum
                     ORDER BY key_column.ordinality
                 ) = ARRAY[expected.referenced_column]::text[]
           )
           THEN 'PRESENT'
           ELSE 'MISSING'
       END AS result
FROM expected_foreign_keys AS expected
ORDER BY expected.schema_name, expected.table_name, expected.column_name;

-- PostgreSQL table grants visible for the connected role.
SELECT grantee, table_schema, table_name, privilege_type
FROM information_schema.role_table_grants
WHERE table_schema IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'reconciliation_schema', 'calculation_schema', 'reporting_schema',
    'notification_schema'
)
  AND grantee = current_user
ORDER BY table_schema, table_name, privilege_type;

-- Effective privileges for current_user, including inherited role and PUBLIC grants.
-- Connect in Eclipse as the same database role used by the application.
WITH expected_schemas(schema_name) AS (
    VALUES
        ('identity_schema'),
        ('configuration_schema'),
        ('ingestion_schema'),
        ('reconciliation_schema'),
        ('calculation_schema'),
        ('reporting_schema'),
        ('notification_schema')
)
SELECT current_user AS checked_role,
       expected.schema_name,
       CASE
           WHEN EXISTS (
               SELECT 1
               FROM pg_namespace AS present
               WHERE present.nspname = expected.schema_name
           )
           THEN has_schema_privilege(current_user, expected.schema_name, 'USAGE')
           ELSE FALSE
       END AS effective_schema_usage
FROM expected_schemas AS expected
ORDER BY expected.schema_name;

SELECT current_user AS checked_role,
       namespace.nspname AS schema_name,
       relation.relname AS table_name,
       has_table_privilege(current_user, relation.oid, 'SELECT') AS can_select,
       has_table_privilege(current_user, relation.oid, 'INSERT') AS can_insert,
       has_table_privilege(current_user, relation.oid, 'UPDATE') AS can_update,
       has_table_privilege(current_user, relation.oid, 'DELETE') AS can_delete
FROM pg_class AS relation
JOIN pg_namespace AS namespace ON namespace.oid = relation.relnamespace
WHERE namespace.nspname IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'reconciliation_schema', 'calculation_schema', 'reporting_schema',
    'notification_schema'
)
  AND relation.relkind IN ('r', 'p')
ORDER BY namespace.nspname, relation.relname;

SELECT current_user AS checked_role,
       namespace.nspname AS schema_name,
       sequence_relation.relname AS sequence_name,
       has_sequence_privilege(current_user, sequence_relation.oid, 'USAGE') AS can_use,
       has_sequence_privilege(current_user, sequence_relation.oid, 'SELECT') AS can_select,
       has_sequence_privilege(current_user, sequence_relation.oid, 'UPDATE') AS can_update
FROM pg_class AS sequence_relation
JOIN pg_namespace AS namespace ON namespace.oid = sequence_relation.relnamespace
WHERE namespace.nspname IN (
    'identity_schema', 'configuration_schema', 'ingestion_schema',
    'reconciliation_schema', 'calculation_schema', 'reporting_schema',
    'notification_schema'
)
  AND sequence_relation.relkind = 'S'
ORDER BY namespace.nspname, sequence_relation.relname;

-- Application permission catalog; no credentials or hashes are included.
SELECT code, name, status
FROM identity_schema.permissions
ORDER BY code;

-- Current role-to-permission assignments.
SELECT role.name AS role_name,
       role.status AS role_status,
       permission.code AS permission_code,
       permission.status AS permission_status
FROM identity_schema.roles AS role
LEFT JOIN identity_schema.role_permissions AS mapping ON mapping.role_id = role.id
LEFT JOIN identity_schema.permissions AS permission ON permission.id = mapping.permission_id
ORDER BY role.name, permission.code;

WITH expected_role_permissions(role_name, permission_codes) AS (
    VALUES
        ('Regulatory Admin', ARRAY['CODE_MASTER_READ', 'CONFIGURATION_READ', 'LOOKUP_READ', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'REPORT_TEMPLATE_CREATE', 'REPORT_TEMPLATE_READ', 'REPORT_TEMPLATE_UPDATE', 'SESSION_TERMINATE']::text[]),
        ('Data Operations Analyst', ARRAY['DATA_FEED_CREATE', 'DATA_FEED_READ', 'DATA_FEED_UPDATE', 'DATA_SUBMISSION_CREATE', 'DATA_SUBMISSION_READ', 'INGESTION_READ', 'INGESTION_SCHEDULE_READ', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'SESSION_TERMINATE', 'SOURCE_SYSTEM_CREATE', 'SOURCE_SYSTEM_READ', 'SOURCE_SYSTEM_UPDATE', 'SUBMISSION_REPROCESS', 'SUBMISSION_RETRY', 'SUBMISSION_SUBMIT', 'SUBMISSION_VALIDATE']::text[]),
        ('Data Quality Analyst', ARRAY['DQ_READ', 'DQ_UPDATE', 'EXCEPTION_CREATE', 'EXCEPTION_READ', 'INVESTIGATION_READ', 'INVESTIGATION_UPDATE', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'RECONCILIATION_EXECUTE', 'RECONCILIATION_READ', 'ROOT_CAUSE_READ', 'SESSION_TERMINATE', 'VARIANCE_ANALYSIS_EXECUTE', 'VARIANCE_ANALYSIS_READ']::text[]),
        ('Regulatory Reporting Analyst', ARRAY['DOCUMENT_CREATE', 'DOCUMENT_READ', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'REPORT_GENERATE', 'REPORT_READ', 'REPORT_REQUEST_CANCEL', 'REPORT_REQUEST_CREATE', 'REPORT_REQUEST_READ', 'REPORT_REQUEST_UPDATE', 'REPORT_SUBMIT', 'REPORT_TEMPLATE_READ', 'SESSION_TERMINATE', 'WORKFLOW_READ']::text[]),
        ('Risk Analyst', ARRAY['CALCULATION_EXECUTE', 'CALCULATION_READ', 'DOCUMENT_READ', 'DQ_READ', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'RECONCILIATION_READ', 'REPORT_READ', 'REPORT_RISK_REVIEW', 'SESSION_TERMINATE', 'VARIANCE_ANALYSIS_READ', 'WORKFLOW_READ']::text[]),
        ('Finance Approver', ARRAY['CALCULATION_APPROVE', 'CALCULATION_READ', 'DOCUMENT_READ', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'REPORT_FINANCE_REVIEW', 'REPORT_READ', 'SESSION_TERMINATE', 'WORKFLOW_READ']::text[]),
        ('Compliance Officer', ARRAY['DOCUMENT_READ', 'EXCEPTION_READ', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'REPORT_COMPLIANCE_APPROVE', 'REPORT_READ', 'SESSION_TERMINATE', 'WORKFLOW_READ']::text[]),
        ('Senior Manager', ARRAY['DOCUMENT_READ', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'QUERY_READ', 'QUERY_UPDATE', 'REPORT_MANAGEMENT_APPROVE', 'REPORT_READ', 'SESSION_TERMINATE', 'WORKFLOW_ASSIGN', 'WORKFLOW_READ']::text[]),
        ('Auditor', ARRAY['AUDIT_READ', 'CALCULATION_READ', 'DOCUMENT_READ', 'DQ_READ', 'EXCEPTION_READ', 'INVESTIGATION_READ', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'QUERY_READ', 'RECONCILIATION_READ', 'REPORT_READ', 'REPORT_REQUEST_READ', 'REPORT_TEMPLATE_READ', 'ROOT_CAUSE_READ', 'SESSION_TERMINATE', 'VARIANCE_ANALYSIS_READ', 'WORKFLOW_READ']::text[]),
        ('Regulatory Reviewer', ARRAY['DOCUMENT_READ', 'PASSWORD_CHANGE', 'PROFILE_READ', 'PROFILE_UPDATE', 'QUERY_READ', 'QUERY_UPDATE', 'REPORT_READ', 'REPORT_REGULATORY_REVIEW', 'SESSION_TERMINATE', 'WORKFLOW_READ']::text[])
),
expected_permissions AS (
    SELECT role_name, permission_codes
    FROM expected_role_permissions
    UNION ALL
    SELECT
        'Super Admin',
        COALESCE(
            array_agg(code::text ORDER BY code),
            ARRAY[]::text[]
        )
    FROM identity_schema.permissions
    WHERE status = 'ACTIVE'
),
actual_permissions AS (
    SELECT expected.role_name,
           role.status AS role_status,
           COALESCE(
               array_agg(permission.code::text ORDER BY permission.code)
                   FILTER (WHERE permission.status = 'ACTIVE'),
               ARRAY[]::text[]
           ) AS active_codes,
           COALESCE(
               array_agg(permission.code::text ORDER BY permission.code)
                   FILTER (WHERE permission.status <> 'ACTIVE'),
               ARRAY[]::text[]
           ) AS inactive_codes
    FROM expected_permissions AS expected
    LEFT JOIN identity_schema.roles AS role ON role.name = expected.role_name
    LEFT JOIN identity_schema.role_permissions AS mapping ON mapping.role_id = role.id
    LEFT JOIN identity_schema.permissions AS permission ON permission.id = mapping.permission_id
    GROUP BY expected.role_name, role.status
)
SELECT expected.role_name,
       expected.permission_codes AS expected_active_permissions,
       actual.active_codes AS actual_active_permissions,
       actual.inactive_codes AS mapped_inactive_permissions,
       actual.role_status,
       CASE
           WHEN actual.role_status = 'ACTIVE'
            AND actual.active_codes @> expected.permission_codes
            AND expected.permission_codes @> actual.active_codes
            AND cardinality(actual.inactive_codes) = 0 THEN 'MATCH'
           ELSE 'MISMATCH'
       END AS result
FROM expected_permissions AS expected
LEFT JOIN actual_permissions AS actual ON actual.role_name = expected.role_name
ORDER BY expected.role_name;

WITH expected_employees(username, email, role_name) AS (
    VALUES
        ('EMP1001', 'emp1001@example.invalid', 'Super Admin'),
        ('EMP1002', 'emp1002@example.invalid', 'Regulatory Admin'),
        ('EMP1003', 'emp1003@example.invalid', 'Data Operations Analyst'),
        ('EMP1004', 'emp1004@example.invalid', 'Data Quality Analyst'),
        ('EMP1005', 'emp1005@example.invalid', 'Regulatory Reporting Analyst'),
        ('EMP1006', 'emp1006@example.invalid', 'Risk Analyst'),
        ('EMP1007', 'emp1007@example.invalid', 'Finance Approver'),
        ('EMP1008', 'emp1008@example.invalid', 'Compliance Officer'),
        ('EMP1009', 'emp1009@example.invalid', 'Senior Manager'),
        ('EMP1010', 'emp1010@example.invalid', 'Auditor'),
        ('EMP1011', 'emp1011@example.invalid', 'Regulatory Reviewer')
)
SELECT expected.username,
       expected.email AS expected_email,
       user_record.email AS actual_email,
       COALESCE(user_record.status, 'MISSING') AS user_status,
       user_record.account_locked,
       expected.role_name AS expected_role,
       COALESCE(
           string_agg(DISTINCT role.name, ', ' ORDER BY role.name),
           'MISSING'
       ) AS actual_roles,
       CASE
           WHEN user_record.id IS NOT NULL
            AND lower(user_record.email) = expected.email
            AND user_record.status = 'ACTIVE'
            AND NOT user_record.account_locked
            AND count(DISTINCT role.id) = 1
            AND count(DISTINCT role.id) FILTER (
                WHERE role.name = expected.role_name AND role.status = 'ACTIVE'
            ) = 1
           THEN 'MATCH'
           ELSE 'MISMATCH'
       END AS result
FROM expected_employees AS expected
LEFT JOIN identity_schema.users AS user_record ON user_record.username = expected.username
LEFT JOIN identity_schema.user_roles AS user_role ON user_role.user_id = user_record.id
LEFT JOIN identity_schema.roles AS role ON role.id = user_role.role_id
GROUP BY expected.username, user_record.id, user_record.status,
         user_record.email, user_record.account_locked, expected.email, expected.role_name
ORDER BY expected.username;

WITH expected_banks(code, name, country) AS (
    VALUES
        ('DEMO001', 'BaselTrack Demo Bank', 'India'),
        ('DEMO002', 'BaselTrack Test Bank', 'India')
)
SELECT expected.code,
       expected.name AS expected_name,
       bank.name AS actual_name,
       expected.country AS expected_country,
       bank.country AS actual_country,
       COALESCE(bank.status, 'MISSING') AS actual_status,
       CASE
           WHEN bank.id IS NULL THEN 'MISSING'
           WHEN bank.name = expected.name
            AND bank.country = expected.country
            AND bank.status = 'ACTIVE' THEN 'MATCH'
           ELSE 'CONFLICT'
       END AS result
FROM expected_banks AS expected
LEFT JOIN identity_schema.banks AS bank ON bank.code = expected.code
ORDER BY expected.code;

WITH expected_access(username, bank_codes) AS (
    VALUES
        ('EMP1001', ARRAY['DEMO001', 'DEMO002']::text[]),
        ('EMP1002', ARRAY['DEMO001', 'DEMO002']::text[]),
        ('EMP1003', ARRAY['DEMO001']::text[]),
        ('EMP1004', ARRAY['DEMO001']::text[]),
        ('EMP1005', ARRAY['DEMO001']::text[]),
        ('EMP1006', ARRAY['DEMO001']::text[]),
        ('EMP1007', ARRAY['DEMO001']::text[]),
        ('EMP1008', ARRAY['DEMO001']::text[]),
        ('EMP1009', ARRAY['DEMO001']::text[]),
        ('EMP1010', ARRAY['DEMO001', 'DEMO002']::text[]),
        ('EMP1011', ARRAY['DEMO001']::text[])
),
actual_access AS (
    SELECT expected.username,
           COALESCE(
               array_agg(DISTINCT bank.code::text ORDER BY bank.code::text)
                   FILTER (WHERE bank.code IS NOT NULL),
               ARRAY[]::text[]
           ) AS actual_bank_codes,
           COALESCE(
               bool_and(access_record.status = 'ACTIVE')
                   FILTER (WHERE access_record.id IS NOT NULL),
               FALSE
           ) AS all_access_active
    FROM expected_access AS expected
    LEFT JOIN identity_schema.users AS user_record
           ON user_record.username = expected.username
    LEFT JOIN identity_schema.user_bank_access AS access_record
           ON access_record.user_id = user_record.id
    LEFT JOIN identity_schema.banks AS bank
           ON bank.id = access_record.bank_id
    GROUP BY expected.username
)
SELECT expected.username,
       expected.bank_codes AS expected_bank_codes,
       actual.actual_bank_codes,
       actual.all_access_active,
       CASE
           WHEN actual.actual_bank_codes = expected.bank_codes
            AND actual.all_access_active THEN 'MATCH'
           ELSE 'MISMATCH'
       END AS result
FROM expected_access AS expected
LEFT JOIN actual_access AS actual ON actual.username = expected.username
ORDER BY expected.username;

COMMIT;
