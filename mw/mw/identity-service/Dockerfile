# Build context is repository root: podman build -f identity-service/Dockerfile .
FROM docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY identity-service/target/identity-service-1.0.0.jar /app/app.jar
USER 10001:10001
EXPOSE 8022
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
