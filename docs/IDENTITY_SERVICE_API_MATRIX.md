# Identity Service API Matrix

All 35 business endpoints have dedicated controllers and service methods. Authentication,
user, role, bank, password, session, profile, and dashboard modules are separated. The implementation
is source-complete; live PostgreSQL and end-to-end Gateway verification remain blocked.

| Module | APIs | Status |
|---|---:|---|
| Authentication | 7 | Implemented with delivery/provisioning blockers |
| User management | 7 | Implemented |
| Role management | 5 | Implemented |
| Bank access | 3 | Implemented |
| Bank management | 4 | Implemented |
| Password policy/history | 3 | Implemented |
| Sessions | 3 | Implemented |
| Profile | 2 | Implemented |
| Dashboard | 1 | Implemented |

The public authentication endpoints are login, refresh, forgot-password, reset-token validation,
and reset-password. Logout and change-password are protected.
