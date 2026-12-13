# Local Swagger Testing Guide

This short legacy entry now points to the source-verified manual guide:
[BaselTrack Complete Swagger Testing Guide](BASELTRACK_COMPLETE_SWAGGER_TESTING_GUIDE.md).

The current local database is initialized and contains the approved development identities,
banks and permission mappings. The 250-operation live OpenAPI inventory and six historical routes
that are no longer published are documented in
[OPENAPI_242_CONTRACT_MATRIX.md](OPENAPI_242_CONTRACT_MATRIX.md).

Do not follow old instructions that say the local database is unverified, users are not provisioned,
or the Reporting schema and stage permissions are pending. Do not change `.env`, restart healthy
services, or perform state-changing business API calls without explicit test authorization.
