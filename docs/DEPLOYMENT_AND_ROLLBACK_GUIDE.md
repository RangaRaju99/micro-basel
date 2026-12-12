# Deployment and Rollback Guide

Deployment is disabled until database, registry and service verification are approved. A deployment should verify health endpoints, Eureka registration, Swagger availability and service credentials.

Rollback should preserve the previous immutable image tag and environment configuration.
