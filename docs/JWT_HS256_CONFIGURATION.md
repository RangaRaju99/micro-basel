# JWT HS256 Configuration

The private `.env` contains one Base64-encoded `BASELTRACK_SECRET` with at least 32 random bytes.
The local environment loader derives a domain-separated HS256 `JWT_SECRET` using HKDF-SHA256.
Only Identity Service and API Gateway receive the derived JWT key; business services do not.
Identity Service signs access tokens with HS256 and includes `jti`, `sub`, `username`, `roles`,
`permissions`, `bankIds`, `sid`, `iss`, `aud`, `iat`, and `exp`.

The master secret is never exported to a Java process. Internal caller-to-target keys use different
HKDF context labels and are never the JWT key. The loader validates the master as Base64 with at
least 32 decoded bytes. No RSA, PEM, keystore, or public/private key configuration is used.
