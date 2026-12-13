-- Remote development accounts must be provisioned by the approved JDBC bootstrap.
-- Do not enter cleartext passwords or password hashes into Eclipse SQL Scrapbook.
-- The companion PowerShell command loads the existing private environment and invokes
-- the Identity service with BCrypt, explicit target checks, dry-run, and transaction guards.
-- This file intentionally fails closed if someone attempts direct SQL provisioning.
DO $remote_development_access_guard$
BEGIN
    RAISE EXCEPTION
        'Direct SQL development-account provisioning is disabled; use scripts/initialize-development-access-remote.ps1';
END
$remote_development_access_guard$;
