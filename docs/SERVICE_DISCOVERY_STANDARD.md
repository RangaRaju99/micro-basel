# Service Discovery Standard

Every client uses `spring.application.name`, `eureka.client.register-with-eureka=true`,
`eureka.client.fetch-registry=true`, a configurable `defaultZone`, and a unique
`${spring.application.name}:${INSTANCE_ID:${server.port}}` instance ID.

Hostnames are used by default; `EUREKA_PREFER_IP` controls IP-based advertisement. The API Gateway
uses `lb://` routes and Spring Cloud LoadBalancer. Feign clients use service names rather than
hardcoded URLs.

If no eligible instance exists, gateway or Feign paths must return a safe service-unavailable
response rather than fake successful data. Eureka outage may still permit cached registry use.
