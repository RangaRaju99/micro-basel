# Build context is repository root: podman build -f reconciliation-service/Dockerfile .
FROM docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY reconciliation-service/target/reconciliation-service-1.0.0.jar /app/app.jar
USER 10001:10001
EXPOSE 8026
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
