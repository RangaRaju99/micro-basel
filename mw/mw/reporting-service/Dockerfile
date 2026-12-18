# Build context is repository root: podman build -f reporting-service/Dockerfile .
FROM docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY reporting-service/target/reporting-service-1.0.0.jar /app/app.jar
USER 10001:10001
EXPOSE 8027
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
