INSERT INTO identity_schema.permissions(code, name) VALUES
    ('CALCULATION_APPROVE', 'Approve or reject calculation results'),
    ('REPORT_REQUEST_CANCEL', 'Cancel report requests'),
    ('REPORT_GENERATE', 'Generate or regenerate reports'),
    ('REPORT_APPROVE', 'Approve or reject reports'),
    ('REPORT_SUBMIT', 'Submit reports'),
    ('REPORT_EXPORT', 'Export reports'),
    ('REPORT_ARCHIVE', 'Archive reports'),
    ('WORKFLOW_CREATE', 'Create workflows'),
    ('WORKFLOW_ASSIGN', 'Assign or reassign workflows'),
    ('WORKFLOW_APPROVE', 'Approve or reject workflows')
ON CONFLICT (code) DO NOTHING;

UPDATE identity_schema.permissions
SET status = 'INACTIVE'
WHERE code IN ('REPORT_UPDATE', 'WORKFLOW_UPDATE');
