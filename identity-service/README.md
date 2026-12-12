# Identity Service

Identity Service owns user, role, bank, password, session, and authentication lifecycle data in
`identity_schema`. It signs HS256 access tokens using `JWT_SECRET` and accepts only verified internal
trusted headers from the gateway or approved service callers.

Public authentication endpoints are login, refresh, forgot-password, reset-token validation, and
reset-password. Logout and change-password require authenticated internal identity.

No public registration, SMTP delivery, or hardcoded administrator credentials are provided.
