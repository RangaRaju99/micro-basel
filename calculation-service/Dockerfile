FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY pom.xml ./
COPY calculation-service/pom.xml calculation-service/pom.xml
COPY calculation-service/src calculation-service/src
RUN mvn -f pom.xml -pl calculation-service -am -DskipTests package
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring
WORKDIR /app
COPY --from=build /workspace/calculation-service/target/calculation-service-1.0.0.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java","-jar","/app/app.jar"]
