FROM maven:3.8.1-openjdk-17 AS builder
WORKDIR /app
COPY . .
RUN mvn clean install -DskipTests

FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY --from=builder /app/credit-score-service/target/credit-score-service-1.0.0.jar credit-score-service.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "credit-score-service.jar"]

