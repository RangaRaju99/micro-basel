INSERT INTO identity_schema.roles(name, description) VALUES
('ADMIN','System administrator'), ('OPERATOR','Operations user'), ('ANALYST','Risk analyst'),
('REPORT_VIEWER','Regulatory report viewer'), ('AUDITOR','Audit reviewer')
ON CONFLICT (name) DO NOTHING;
INSERT INTO identity_schema.password_policies(id, minimum_length, maximum_length, expiry_days,
    lockout_attempts, require_uppercase, require_lowercase, require_digit, require_special, history_count)
VALUES (1, 12, 128, 90, 5, TRUE, TRUE, TRUE, TRUE, 5)
ON CONFLICT (id) DO NOTHING;

INSERT INTO identity_schema.permissions(code, name) VALUES
('USER_CREATE','Create users'), ('USER_UPDATE','Update users'), ('USER_READ','Read users'),
('USER_UNLOCK','Unlock users'), ('ROLE_CREATE','Create roles'), ('ROLE_UPDATE','Update roles'),
('ROLE_READ','Read roles'), ('ROLE_DELETE','Delete roles'), ('BANK_CREATE','Create banks'),
('BANK_UPDATE','Update banks'), ('BANK_READ','Read banks'),
('BANK_ACCESS_READ','Read bank access'), ('BANK_ACCESS_UPDATE','Update bank access'),
('PASSWORD_POLICY_READ','Read password policy'), ('PASSWORD_POLICY_UPDATE','Update password policy'),
('PASSWORD_HISTORY_READ','Read password history'), ('SESSION_READ','Read sessions'),
('SESSION_TERMINATE','Terminate sessions'), ('DASHBOARD_READ','Read user dashboard'),
('PASSWORD_CHANGE','Change password'), ('PROFILE_READ','Read profile'), ('PROFILE_UPDATE','Update profile'),
('CODE_MASTER_CREATE','Create code masters'), ('CODE_MASTER_UPDATE','Update code masters'),
('CODE_MASTER_READ','Read code masters'), ('CODE_MASTER_DELETE','Delete code masters'),
('MODULE_CREATE','Create modules'), ('MODULE_UPDATE','Update modules'), ('MODULE_READ','Read modules'),
('MODULE_DELETE','Delete modules'), ('CONFIGURATION_CREATE','Create configurations'),
('CONFIGURATION_UPDATE','Update configurations'), ('CONFIGURATION_READ','Read configurations'),
('CONFIGURATION_DELETE','Delete configurations'), ('LOOKUP_READ','Read lookups'),
('AUDIT_CREATE','Create audit events'), ('AUDIT_READ','Read audit events'),
('SOURCE_SYSTEM_CREATE','Create source systems'), ('SOURCE_SYSTEM_UPDATE','Update source systems'),
('SOURCE_SYSTEM_READ','Read source systems'), ('SOURCE_SYSTEM_DELETE','Delete source systems'),
('DATA_FEED_CREATE','Create data feeds'), ('DATA_FEED_UPDATE','Update data feeds'),
('DATA_FEED_READ','Read data feeds'), ('DATA_FEED_DELETE','Delete data feeds'),
('INGESTION_SCHEDULE_CREATE','Create ingestion schedules'), ('INGESTION_SCHEDULE_UPDATE','Update ingestion schedules'),
('INGESTION_SCHEDULE_READ','Read ingestion schedules'), ('DATA_SUBMISSION_CREATE','Create submissions'),
('DATA_SUBMISSION_READ','Read submissions'), ('DATA_SUBMISSION_DELETE','Delete submissions'),
('INGESTION_READ','Read ingestion'), ('DQ_UPDATE','Update data quality'), ('DQ_READ','Read data quality'),
('RECONCILIATION_EXECUTE','Execute reconciliation'), ('RECONCILIATION_READ','Read reconciliation'),
('VARIANCE_ANALYSIS_EXECUTE','Execute variance analysis'), ('VARIANCE_ANALYSIS_READ','Read variance analysis'),
('EXCEPTION_CREATE','Create exceptions'), ('EXCEPTION_READ','Read exceptions'),
('ROOT_CAUSE_READ','Read root causes'), ('INVESTIGATION_UPDATE','Update investigations'),
('INVESTIGATION_READ','Read investigations'), ('APPROVAL_UPDATE','Update approvals'),
('CALCULATION_EXECUTE','Execute calculations'), ('CALCULATION_READ','Read calculations'),
('REPORT_REQUEST_CREATE','Create report requests'), ('REPORT_REQUEST_UPDATE','Update report requests'),
('REPORT_REQUEST_READ','Read report requests'), ('REPORT_TEMPLATE_CREATE','Create report templates'),
('REPORT_TEMPLATE_UPDATE','Update report templates'), ('REPORT_TEMPLATE_READ','Read report templates'),
('REPORT_UPDATE','Update reports'), ('REPORT_READ','Read reports'),
('DOCUMENT_CREATE','Create documents'), ('DOCUMENT_READ','Read documents'), ('DOCUMENT_DELETE','Delete documents'),
('WORKFLOW_UPDATE','Update workflows'), ('WORKFLOW_READ','Read workflows'),
('QUERY_UPDATE','Update queries'), ('QUERY_READ','Read queries'), ('QUERY_DELETE','Delete queries')
ON CONFLICT (code) DO NOTHING;
