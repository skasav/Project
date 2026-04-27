FROM maven:3.8.1-openjdk-17 AS builder
WORKDIR /app
COPY . .
RUN mvn clean install -DskipTests

FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY --from=builder /app/report-service/target/report-service-1.0.0.jar report-service.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "report-service.jar"]

