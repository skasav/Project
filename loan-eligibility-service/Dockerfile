FROM maven:3.8.1-openjdk-17 AS builder
WORKDIR /app
COPY . .
RUN mvn clean install -DskipTests

FROM eclipse-temurin:17-jdk-alpine
WORKDIR /app
COPY --from=builder /app/loan-eligibility-service/target/loan-eligibility-service-1.0.0.jar loan-eligibility-service.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "loan-eligibility-service.jar"]

