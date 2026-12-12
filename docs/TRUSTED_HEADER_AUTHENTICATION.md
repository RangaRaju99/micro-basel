# Trusted Header Authentication

Reserved headers are removed from client requests and regenerated only after JWT/session
authentication. Downstream services reject missing, duplicate, altered, expired, or replayed
internal requests. The caller identity is not trusted until HMAC verification succeeds.
