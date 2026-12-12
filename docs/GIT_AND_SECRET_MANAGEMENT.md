# Git and Secret Management

The root `.gitignore` excludes `.env`, build output, logs and JAR files while tracking `.env.example`. Docker and service ignore files exclude secrets and build directories. `.env` is preserved when present; never replace it from the example file.

Do not commit real database passwords, `BASELTRACK_SECRET`, derived JWT/internal signing keys, or employee passwords. The loader derives keys in memory and injects only the keys required by the selected process. Jenkins must use credential IDs and credential files rather than repository values.

Credentials included in shared or pasted configuration snapshots must be treated as exposed and rotated before runtime use. Do not copy their values into source, logs, documentation, or this repository.
