FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY pom.xml ./
COPY reporting-service/pom.xml reporting-service/pom.xml
COPY reporting-service/src reporting-service/src
RUN mvn -f pom.xml -pl reporting-service -am -DskipTests package
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring
WORKDIR /app
COPY --from=build /workspace/reporting-service/target/reporting-service-1.0.0.jar app.jar
EXPOSE 8086
ENTRYPOINT ["java","-jar","/app/app.jar"]
