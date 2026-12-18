# Build context is repository root: podman build -f ingestion-service/Dockerfile .
FROM docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY ingestion-service/target/ingestion-service-1.0.0.jar /app/app.jar
USER 10001:10001
EXPOSE 8024
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
