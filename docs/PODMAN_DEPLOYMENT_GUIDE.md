# Podman Deployment Guide

Podman deployment is disabled until database, Eureka and secrets are approved.

Example build command after enabling the environment:

`podman build -f identity-service/Dockerfile -t baseltrack/identity-service:dev .`

Do not execute container commands during local Maven development or Phase 19 verification.
