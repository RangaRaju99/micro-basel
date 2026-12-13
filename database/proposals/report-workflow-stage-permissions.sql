-- PROPOSAL ONLY: do not execute without explicit approval.
-- Adds separate least-privilege permissions for report workflow decisions.
-- This file is intentionally not referenced by database/initialize-baseltrack.sql.
BEGIN;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM identity_schema.permissions
        WHERE code IN (
            'REPORT_RISK_REVIEW',
            'REPORT_FINANCE_REVIEW',
            'REPORT_COMPLIANCE_APPROVE',
            'REPORT_MANAGEMENT_APPROVE',
            'REPORT_REGULATORY_REVIEW'
        )
          AND status <> 'ACTIVE'
    ) THEN
        RAISE EXCEPTION 'A proposed stage permission already exists but is not active; review manually';
    END IF;
END
$$;

INSERT INTO identity_schema.permissions(code, name, description)
VALUES
    ('REPORT_RISK_REVIEW', 'Review report as Risk', 'Perform the designated independent Risk review stage'),
    ('REPORT_FINANCE_REVIEW', 'Review report as Finance', 'Perform the designated Finance review stage'),
    ('REPORT_COMPLIANCE_APPROVE', 'Clear report compliance', 'Perform the mandatory Compliance clearance stage'),
    ('REPORT_MANAGEMENT_APPROVE', 'Approve report management', 'Perform final management approval before submission'),
    ('REPORT_REGULATORY_REVIEW', 'Review report as regulator', 'Perform the designated Regulatory Reviewer stage')
ON CONFLICT (code) DO NOTHING;

COMMIT;
