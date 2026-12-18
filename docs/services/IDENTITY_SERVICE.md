# Identity Service

**Module owners:** Raju, Charan, Subiksha.

Identity Service owns user, role, bank, password, session, and authentication lifecycle data in
`identity_schema`. It signs HS256 access tokens using `JWT_SECRET` and accepts only verified internal
trusted headers from the gateway or approved service callers.

Public authentication endpoints are login, refresh, forgot-password, reset-token validation, and
reset-password. Logout and change-password require authenticated internal identity.

No public registration, SMTP delivery, or hardcoded administrator credentials are provided.

**Responsibilities:** Maintains identity and access records; issues, refreshes,
and revokes authentication sessions; enforces password and OTP policies; and
provides internal identity/session verification to trusted callers.

See the [ownership matrix](../project/TEAM_OWNERSHIP.md) for shared audit
responsibilities and the [authentication guide](../api/AUTHENTICATION_AND_OTP.md)
for supported flows.
