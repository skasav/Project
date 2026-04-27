# Plan: Project Setup & Infrastructure

## Task Groups

### Task Group 1: Maven Multi-Module Project Structure
**Independently Implementable**: Yes
**Deliverable**: Parent pom.xml with dependency management, module definition

**Tasks**:
1. Create parent pom.xml with Spring Boot 3.2.x, Spring Cloud 2023.0.x dependency management
2. Define Maven modules for all services
3. Create pom.xml template for microservices modules
4. Set Java 17 as source/target version
5. Configure Maven compiler plugin and Surefire plugin

**Dependencies**: None

---

### Task Group 2: commons Module (Shared Code)
**Independently Implementable**: Yes
**Deliverable**: Shared DTOs, exception classes, utility functions

**Tasks**:
1. Create commons module structure
2. Implement global exception classes:
   - `CustomerNotFoundException`, `InvalidCustomerException`
   - `CreditScoreCalculationException`
   - `EligibilityCheckException`
   - `ReportGenerationException`
3. Create global exception handler (@RestControllerAdvice)
4. Implement standardized error response DTO
5. Create common DTOs for response wrapping
6. Add validation utilities

**Dependencies**: None

---

### Task Group 3: Eureka Server Service
**Independently Implementable**: Yes
**Deliverable**: Working Eureka Server on port 8761

**Tasks**:
1. Create eureka-server Spring Boot module
2. Add Spring Cloud Eureka Server dependency
3. Implement @EnableEurekaServer annotation
4. Configure application.yml:
   - Port 8761
   - Disable client-side registration (server only)
   - Health check settings
5. Create Dockerfile for eureka-server
6. Create startup shell script (optional)

**Dependencies**: Parent pom.xml

---

### Task Group 4: Config Server Service
**Independently Implementable**: Yes
**Deliverable**: Working Config Server on port 8888

**Tasks**:
1. Create config-server Spring Boot module
2. Add Spring Cloud Config Server dependency
3. Implement @EnableConfigServer annotation
4. Configure application.yml:
   - Port 8888
   - Git backend with local repository path (or GitHub)
   - Profile settings
5. Create config file repository structure
6. Create Dockerfile for config-server
7. Document configuration file location and format

**Dependencies**: Parent pom.xml

---

### Task Group 5: Database Schema Initialization
**Independently Implementable**: Yes
**Deliverable**: SQL scripts for all services' schemas

**Tasks**:
1. Create schema definitions for Customer Service:
   - customers table
   - kyc_details table
2. Create schema definitions for Credit Score Service:
   - credit_profiles table
   - credit_history table
   - scoring_rules table
3. Create schema definitions for Loan Eligibility Service:
   - loan_eligibility table
   - eligibility_rules table
4. Create schema definitions for Report Service:
   - credit_reports table
   - report_history table
5. Create init-db.sql with all schemas
6. Configure PostgreSQL initialization in docker-compose

**Dependencies**: None (SQL only)

---

### Task Group 6: Docker Compose Orchestration
**Independently Implementable**: Partially (needs Dockerfiles from other task groups)
**Deliverable**: Complete docker-compose.yml

**Tasks**:
1. Create docker-compose.yml with:
   - PostgreSQL service (volume-persisted)
   - Eureka Server service
   - Config Server service
   - Prometheus service
   - Grafana service
2. Define network bridge for inter-service communication
3. Set environment variables for database connections
4. Configure volume mounts for database persistence
5. Configure init SQL script for PostgreSQL
6. Add service dependency ordering (depends_on)

**Dependencies**: Task Groups 3, 4, 7, 8, 9

---

### Task Group 7: Prometheus Configuration
**Independently Implementable**: Yes
**Deliverable**: prometheus.yml and Prometheus service

**Tasks**:
1. Create prometheus.yml configuration file
2. Configure scrape configs for:
   - Eureka Server (/actuator/prometheus)
   - Config Server (/actuator/prometheus)
   - All business services (future, but define placeholders)
3. Set scrape interval (15 seconds)
4. Set evaluation interval (15 seconds)
5. Define alerting rules (optional for MVP)
6. Mount prometheus.yml in docker-compose

**Dependencies**: Task Group 6

---

### Task Group 8: Grafana Setup & Dashboards
**Independently Implementable**: Yes
**Deliverable**: Grafana service with dashboards

**Tasks**:
1. Create Grafana provisioning directory structure
2. Create Prometheus datasource configuration
3. Create dashboard JSON files for:
   - System Overview (JVM metrics)
   - Service Health (Eureka, uptime)
   - API Performance (HTTP metrics)
   - Business Metrics (placeholders for Phase 1+)
4. Configure Grafana admin credentials
5. Mount datasources and dashboards in docker-compose
6. Document Grafana access URL and credentials

**Dependencies**: Task Groups 6, 7

---

### Task Group 9: Documentation & README
**Independently Implementable**: Yes
**Deliverable**: Comprehensive README.md

**Tasks**:
1. Create README.md with:
   - Project overview and architecture description
   - Technology stack summary
   - Project structure explanation
   - Prerequisites and setup instructions
   - Local development workflow (Maven with spring-boot:run)
   - Docker Compose workflow (`docker-compose up --build`)
   - Port mappings and service URLs
   - Accessing Eureka, Grafana, Prometheus
   - Roadmap and phases explanation
   - Contributing guidelines
2. Create ARCHITECTURE.md with:
   - Service descriptions
   - Data flow diagrams (text-based)
   - Communication patterns
   - Monitoring architecture
3. Create SETUP.md with:
   - Step-by-step local environment setup
   - Docker Compose setup and troubleshooting
   - Database access instructions

**Dependencies**: All other task groups

---

## Implementation Order
1. Task Group 1: Maven setup (foundation)
2. Task Group 2: Commons module (used by all services)
3. Task Group 3: Eureka Server
4. Task Group 4: Config Server
5. Task Group 5: Database schemas
6. Task Group 6: Docker Compose (integrates all above)
7. Task Group 7: Prometheus configuration
8. Task Group 8: Grafana dashboards
9. Task Group 9: Documentation

## Notes
- All task groups are production-style (not simplified)
- Dockerfiles for individual services created in Phase 1+
- Configuration repository for Config Server can be local Git repo initially
- All services must use HikariCP connection pooling (Spring Boot default)

