# API Gateway Architecture

The gateway is a reactive Spring Cloud Gateway application. It terminates external HS256 JWTs,
verifies current session and authorization state with Identity Service, applies permission-based
URL authorization, removes client identity headers, signs trusted downstream headers, and routes
through Eureka/LoadBalancer.

It has no database, JPA, or business-domain repository.
