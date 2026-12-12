# Service Environment Variable Matrix

| Service | Required database and signing variables |
|---|---|
| Eureka | `EUREKA_URL`, `EUREKA_HOST`; optional local security variables only when explicitly enabled |
| Gateway | Derived `JWT_SECRET`, JWT settings, `CORS_ALLOWED_ORIGINS`, seven gateway target keys |
| Identity | Shared `DB_USERNAME/PASSWORD`, `DB_URL`, derived `JWT_SECRET`, gateway inbound and Configuration outbound signing keys |
| Configuration | Shared `DB_USERNAME/PASSWORD`, `DB_URL`, gateway inbound and Identity caller signing keys |
| Ingestion | Shared `DB_USERNAME/PASSWORD`, `DB_URL`, gateway inbound signing key |
| Calculation | Shared `DB_USERNAME/PASSWORD`, `DB_URL`, gateway inbound and Reconciliation outbound signing keys |
| Reconciliation | Shared `DB_USERNAME/PASSWORD`, `DB_URL`, gateway inbound and Calculation caller signing keys |
| Reporting | Shared `DB_USERNAME/PASSWORD`, `DB_URL`, gateway inbound signing key |
| Notification | Shared `DB_USERNAME/PASSWORD`, `DB_URL`, gateway inbound signing key |

`BASELTRACK_SECRET` is read only by `scripts/load-env.ps1`; it is never set in an application process.
The loader derives distinct HKDF-SHA256 keys and exposes only the key set required by the selected
service. JWT key material is sent only to Identity and the API Gateway.
