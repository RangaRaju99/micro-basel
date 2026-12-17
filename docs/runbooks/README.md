# BaselTrack runbooks

- [Fresh local PostgreSQL setup and normal startup](./local/README.md)
- [Fresh remote development PostgreSQL setup and normal startup](./remote/README.md)
- [Shared Swagger authentication, OTP, and password-recovery sequence](../api/AUTHENTICATION_AND_OTP.md)
- [Detailed Swagger API execution/reference guide](../../BASELTRACK_SWAGGER_API_EXECUTION_GUIDE.md)

Use the local or remote setup instructions once for the matching database target.
After setup, use only that environment's normal-start command. Never rerun a
baseline schema initializer on an existing database.
