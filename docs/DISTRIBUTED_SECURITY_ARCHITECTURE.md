# Distributed Security Architecture

Identity Service issues tokens and owns session state. API Gateway validates tokens and current
session/authorization state. Business services verify signed internal requests and construct local
SecurityContext. No business service validates the external JWT.
