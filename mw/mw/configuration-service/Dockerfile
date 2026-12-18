# Build context is repository root: podman build -f configuration-service/Dockerfile .
FROM docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY configuration-service/target/configuration-service-1.0.0.jar /app/app.jar
USER 10001:10001
EXPOSE 8023
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
