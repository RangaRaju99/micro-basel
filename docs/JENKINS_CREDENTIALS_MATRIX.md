# Jenkins Credentials Matrix

| Credential ID | Purpose |
|---|---|
| `environment_variable_dev` | DEV credential-file containing environment variables |
| `environment_variable_stage` | STAGE credential-file containing environment variables |
| `container_registry` | Optional registry username/password |

Create separate DEV and STAGE file credentials in Jenkins; keep `BASELTRACK_SECRET`, database
credentials, Gmail settings, and scoped signing inputs in those files only. Keep the registry
username/password in the `container_registry` credential. Do not archive, print, or interpolate a
password into a shell command; the image script sends it through standard input.
