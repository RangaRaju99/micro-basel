FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY pom.xml ./
COPY identity-service/pom.xml identity-service/pom.xml
COPY identity-service/src identity-service/src
RUN mvn -f pom.xml -pl identity-service -am -DskipTests package
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring
WORKDIR /app
COPY --from=build /workspace/identity-service/target/identity-service-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java","-jar","/app/app.jar"]
