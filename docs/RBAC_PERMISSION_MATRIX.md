# RBAC Permission Matrix

The implementation uses `ROLE_*` authorities and explicit permission authorities. Permission
codes are stored in `identity_schema.permissions`; role mappings are stored in
`role_permissions`; user mappings are stored in `user_roles`.

Administrative permission assignment is not bootstrapped with a production administrator.
The initial permission seed is safe master data, but an approved administrator and role mapping
must be provisioned separately.
