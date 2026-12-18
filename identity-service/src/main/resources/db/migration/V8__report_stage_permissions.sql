INSERT INTO identity_schema.permissions(code, name) VALUES
    ('REPORT_RISK_REVIEW', 'Perform the independent report Risk review'),
    ('REPORT_FINANCE_REVIEW', 'Perform the independent report Finance review'),
    ('REPORT_COMPLIANCE_APPROVE', 'Clear report Compliance requirements'),
    ('REPORT_MANAGEMENT_APPROVE', 'Provide final report management approval and submission authorization'),
    ('REPORT_REGULATORY_REVIEW', 'Independently review an internally submitted report')
ON CONFLICT (code) DO NOTHING;
