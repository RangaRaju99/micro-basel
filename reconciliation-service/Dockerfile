FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY pom.xml ./
COPY reconciliation-service/pom.xml reconciliation-service/pom.xml
COPY reconciliation-service/src reconciliation-service/src
RUN mvn -f pom.xml -pl reconciliation-service -am -DskipTests package
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring
WORKDIR /app
COPY --from=build /workspace/reconciliation-service/target/reconciliation-service-1.0.0.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java","-jar","/app/app.jar"]
