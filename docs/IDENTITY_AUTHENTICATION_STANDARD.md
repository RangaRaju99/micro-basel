# Identity Authentication Standard

Identity Service authenticates credentials, creates sessions, and issues HS256 access tokens.
Public endpoints are limited to login, refresh, forgot-password, reset-token validation, and reset.
Logout and change-password require verified internal identity headers.

Passwords use BCrypt. Failed attempts are persisted in a separate transactional component so
authentication exceptions do not roll back lockout updates.
