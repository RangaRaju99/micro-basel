# JWT HS256 Configuration

Only Identity Service and API Gateway receive `JWT_SECRET`. Identity Service signs access tokens
with HS256 and includes `jti`, `sub`, `username`, `roles`, `permissions`, `bankIds`, `sid`,
`iss`, `aud`, `iat`, and `exp`.

The secret must be Base64-encoded with at least 32 decoded bytes. No RSA, PEM, keystore, or
public/private key configuration is used.
