# Build context is repository root: podman build -f eureka-server/Dockerfile .
FROM docker.io/library/eclipse-temurin:17-jre
WORKDIR /app
COPY eureka-server/target/eureka-server-1.0.0.jar /app/app.jar
USER 10001:10001
EXPOSE 8021
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
