# Git and Secret Management

The root `.gitignore` excludes `.env`, build output, logs and JAR files while tracking `.env.example`. Docker and service ignore files exclude secrets and build directories.

Do not commit real database passwords, JWT secrets, Eureka passwords or internal signing keys. Jenkins must use credential IDs and credential files rather than repository values.
