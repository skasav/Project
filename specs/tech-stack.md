# Tech Stack: Credit Scoring Bureau Platform

## Core Technologies

### Language & Framework
- **Java**: 17+
- **Spring Boot**: 3.x latest
- **Build Tool**: Maven (pom.xml)
- **IDE Support**: IntelliJ IDEA, Spring Tool Suite, VS Code

### Database
- **Primary Database**: PostgreSQL 14+
- **ORM**: Hibernate with Spring Data JPA
- **Migrations**: Liquibase (future enhancement)
- **Connection Pooling**: HikariCP (Spring Boot default)

### Microservices Patterns
- **Service Discovery**: Netflix Eureka Server
- **API Gateway**: Spring Cloud Gateway
- **Centralized Configuration**: Spring Cloud Config Server
- **Inter-service Communication**: OpenFeign (declarative HTTP clients)
- **Load Balancing**: Client-side via Spring Cloud LoadBalancer

### Monitoring & Observability
- **Metrics Collection**: Micrometer
- **Metrics Scraping**: Prometheus
- **Visualization**: Grafana
- **Application Health**: Spring Boot Actuator
- **Logging**: SLF4J + Logback (Spring Boot default)

### API Documentation
- **OpenAPI/Swagger**: SpringDoc OpenAPI 2.x
- **API Documentation**: Automatic Swagger UI generation

### Exception Handling & Data Transfer
- **Global Exception Handling**: @RestControllerAdvice, @ExceptionHandler
- **Data Transfer Pattern**: DTO (Data Transfer Objects)
- **Validation**: Jakarta Bean Validation (Jakarta Validators)
- **Serialization**: Jackson (Spring Boot default)

### Containerization & Orchestration
- **Containerization**: Docker (Dockerfile per service)
- **Orchestration**: Docker Compose
- **Networking**: Docker network bridge
- **Volume Management**: Named volumes for database persistence

## Architecture Decisions

### Microservices Breakdown
1. **Customer Service** (Port 8081)
   - Manages customer profiles, KYC, onboarding
   - REST API for customer operations
   - PostgreSQL schema: customers, kyc_details

2. **Credit Score Service** (Port 8082)
   - Scoring engine with rule-based calculation
   - Score history and categorization
   - PostgreSQL schema: credit_profiles, credit_history, scoring_rules

3. **Loan Eligibility Service** (Port 8083)
   - Eligibility decision engine
   - Calls Credit Score Service via OpenFeign
   - PostgreSQL schema: loan_eligibility, eligibility_rules

4. **Report Service** (Port 8084)
   - Generates bureau-style credit reports
   - Aggregates data from all services
   - PostgreSQL schema: credit_reports, report_history

5. **API Gateway** (Port 8080)
   - Entry point for all client requests
   - Routes to appropriate microservices
   - Pre-authentication and logging

6. **Eureka Server** (Port 8761)
   - Service discovery and registration
   - Service health monitoring
   - No database

7. **Config Server** (Port 8888)
   - Centralized configuration management
   - Git-backed configuration storage
   - Refreshable property changes

### Communication Patterns
- **Synchronous**: REST APIs via OpenFeign for service-to-service (e.g., Loan Eligibility calls Credit Score)
- **Asynchronous**: Future enhancement with RabbitMQ/Kafka
- **Gateway**: Spring Cloud Gateway routes all external requests
- **Service Discovery**: Eureka registration and discovery

### Coding Conventions
- **Package Structure**: `com.credit.bureau.[service-name]`
  - `.controller` - REST controllers
  - `.service` - Business logic
  - `.repository` - Data access layer
  - `.entity` - JPA entities
  - `.dto` - Data transfer objects
  - `.exception` - Custom exceptions
  - `.config` - Configuration classes
  - `.client` - Feign clients

- **Naming Conventions**:
  - Services: `*Service` (e.g., CustomerService)
  - Controllers: `*Controller` (e.g., CustomerController)
  - Repositories: `*Repository` (e.g., CustomerRepository)
  - DTOs: `*DTO` (e.g., CustomerDTO)
  - Clients: `*Client` (e.g., CreditScoreClient)

- **Exception Handling**:
  - Custom exception classes extending RuntimeException
  - Global exception handler with standardized error responses
  - HTTP status codes: 400 (Bad Request), 404 (Not Found), 500 (Server Error)

- **Validation**:
  - Request validation via @Valid and @Validated
  - Custom validators for business rules

### Deployment Decisions
- **Local Development**: Maven with spring-boot:run
- **Docker Deployment**: Individual Dockerfiles for each service
- **Orchestration**: Docker Compose for multi-container local deployment
- **Database Migration**: Manual SQL initialization (future: Liquibase)
- **Monitoring Stack**: Prometheus + Grafana in separate containers

## Dependency Versions
```xml
<!-- Core -->
Spring Boot 3.2.x
Spring Cloud 2023.0.x
Java 17

<!-- Database -->
PostgreSQL Driver 42.6.x
Spring Data JPA (included in Spring Boot)
Hibernate 6.x (included in Spring Boot)

<!-- Microservices -->
Spring Cloud Config
Spring Cloud Eureka
Spring Cloud Gateway
OpenFeign 4.x

<!-- Monitoring -->
Micrometer Registry Prometheus
Spring Boot Actuator

<!-- API Documentation -->
SpringDoc OpenAPI 2.x

<!-- Jackson/JSON -->
Jackson Core (included in Spring Boot)
```

## Monitoring Metrics Collected
- **JVM Metrics**: Memory, GC, threads
- **HTTP Metrics**: Request count, latency, error rates
- **Business Metrics**: Credit scores calculated, reports generated, eligibility decisions
- **Database Metrics**: Query performance, connection pool stats
- **Service Metrics**: Uptime, registration status, health checks

## Database Strategy
- **PostgreSQL**: Single shared instance for all microservices (initial)
- **Data Isolation**: Separate schemas per service (future: separate databases per service)
- **Connection Pool**: HikariCP with 20-30 connections per service
- **Backup**: Docker named volume for persistence

## Security Approach
- **API Gateway**: Single entry point
- **Service-to-Service**: OpenFeign with basic authentication (future: JWT/OAuth2)
- **Data**: DTOs prevent direct entity exposure
- **Input Validation**: Bean Validation annotations
- **Exception Handling**: Don't expose internal stack traces

## Future Enhancements (Not in MVP)
- JWT authentication
- API rate limiting
- Circuit breaker (Resilience4j)
- Message queue (RabbitMQ/Kafka)
- Service-to-service authentication
- Distributed tracing (Jaeger/Zipkin)
- Centralized logging (ELK stack)
- Infrastructure as Code (Terraform)

