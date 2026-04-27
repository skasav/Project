# Requirements: Project Setup & Infrastructure

## Feature Overview
Set up the foundation for the Credit Scoring Bureau Platform microservices architecture. This phase establishes the multi-module Maven project structure, initializes infrastructure services (Eureka, Config Server), configures Docker environment, and sets up monitoring infrastructure (Prometheus, Grafana).

## Scope
- **What's Included**:
  - Maven multi-module project setup with parent pom.xml
  - Shared configuration and exception handling patterns
  - Eureka Server (service discovery)
  - Config Server (centralized configuration)
  - PostgreSQL container setup
  - Prometheus and Grafana containers
  - Docker Compose orchestration file
  - Monitoring dashboards
  
- **What's NOT Included** (for later phases):
  - Individual business microservices
  - API Gateway
  - Business logic implementation
  - Integration tests

## Architecture Decisions

### Maven Structure
```
credit-bureau-platform/
├── pom.xml (parent)
├── eureka-server/
├── config-server/
├── customer-service/
├── credit-score-service/
├── loan-eligibility-service/
├── report-service/
├── api-gateway/
└── commons/ (shared DTOs, exceptions, configs)
```

### Port Allocation
- **8080**: API Gateway
- **8761**: Eureka Server
- **8888**: Config Server
- **8081**: Customer Service
- **8082**: Credit Score Service
- **8083**: Loan Eligibility Service
- **8084**: Report Service
- **5432**: PostgreSQL
- **9090**: Prometheus
- **3000**: Grafana

### Database Strategy
- Single PostgreSQL instance for all services
- Separate schemas per service (microservices best practice)
- HikariCP connection pooling (Spring Boot default)

### Monitoring Strategy
- Micrometer for metrics collection
- Prometheus for time-series metrics storage
- Grafana for visualization
- Spring Boot Actuator endpoints

## Key Assumptions
1. PostgreSQL is already installed locally (no setup script needed)
2. Docker Desktop is already installed
3. Java 17+ and Maven are available in PATH
4. Git is available for Config Server (Git-backed configuration)
5. Developers have IntelliJ IDEA or equivalent IDE

## Business Context
- This infrastructure enables independent scaling of microservices
- Eureka provides automatic service discovery (resilience to instance failures)
- Config Server allows runtime configuration changes without redeployment
- Prometheus/Grafana enables production-ready observability
- Docker Compose ensures consistent local development environment

## Constraints
- All services must register with Eureka automatically
- All services must expose Actuator endpoints for metrics
- PostgreSQL schemas must be defined (SQL initialization)
- All microservices follow common exception handling pattern

