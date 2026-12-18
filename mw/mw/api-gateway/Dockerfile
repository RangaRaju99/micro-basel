# Build context is repository root: podman build -f api-gateway/Dockerfile .
FROM docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY api-gateway/target/api-gateway-1.0.0.jar /app/app.jar
USER 10001:10001
EXPOSE 8020
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
