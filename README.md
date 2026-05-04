# Credit Scoring Bureau Platform

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.4-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue)

A comprehensive, production-ready **Enterprise Microservices Architecture** demonstrating best practices with Spring Boot, Spring Cloud, and Docker. This platform simulates a credit scoring bureau similar to TransUnion, with real-world complexity, microservices patterns, and complete observability.

## 🏗️ Architecture Overview

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       ▼
┌─────────────────────────┐
│   API Gateway (8080)    │
│  Spring Cloud Gateway   │
└────────┬────────────────┘
         │
    ┌────┴────────────────────┬────────────────────┬─────────────────┐
    ▼                         ▼                    ▼                 ▼
┌──────────────┐  ┌──────────────────┐  ┌──────────────────┐  ┌───────────────┐
│ Customer     │  │  Credit Score    │  │  Loan            │  │ Report        │
│ Service      │  │  Service         │  │  Eligibility     │  │ Service       │
│ (8081)       │  │  (8082)          │  │  Service (8083)  │  │ (8084)        │
└──────────────┘  └──────────────────┘  └──────────────────┘  └───────────────┘
       │                 │                      │                    │
       └────────────────┬┴──────────────────────┴────────────────────┘
                        │
                    ┌───▼───┐
                    │  PostgreSQL  │
                    │  (5432)      │
                    └──────────────┘

Infrastructure Services:
┌──────────────────┐  ┌──────────────┐
│ Eureka Server    │  │ Config       │
│ (8761)           │  │ Server       │
│ Service Registry │  │ (8888)       │
└──────────────────┘  └──────────────┘

Monitoring Stack:
┌──────────────────┐  ┌────────────┐  ┌──────────────┐  ┌────────────┐
│ Prometheus       │  │ Grafana    │  │ Alertmanager │  │ Zipkin     │
│ (9090)           │  │ (3000)     │  │ (9093)       │  │ (9411)     │
│ Metrics Storage  │  │ Dashboard  │  │ Alerts       │  │ Tracing    │
└──────────────────┘  └────────────┘  └──────────────┘  └────────────┘
```

## 📋 Project Structure

```
credit-bureau-platform/
├── commons/                          # Shared utilities and exceptions
│   ├── src/main/java/
│   │   └── com/credit/bureau/commons/
│   │       ├── exception/           # Global exception handling
│   │       └── dto/                 # Shared DTOs
│   └── pom.xml
│
├── eureka-server/                    # Service Discovery
│   ├── src/main/java/
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── config-server/                    # Centralized Configuration
│   ├── src/main/java/
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── customer-service/                 # Customer Management (8081)
│   ├── src/main/java/
│   │   └── com/credit/bureau/customer/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── entity/
│   │       └── dto/
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── credit-score-service/             # Scoring Engine (8082)
│   ├── src/main/java/
│   │   └── com/credit/bureau/creditscore/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── entity/
│   │       └── dto/
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── loan-eligibility-service/        # Eligibility Engine (8083)
│   ├── src/main/java/
│   │   └── com/credit/bureau/eligibility/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── client/              # Feign clients
│   │       ├── entity/
│   │       └── dto/
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── report-service/                   # Report Generation (8084)
│   ├── src/main/java/
│   │   └── com/credit/bureau/report/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── client/              # Feign clients
│   │       ├── entity/
│   │       └── dto/
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
│
├── api-gateway/                      # API Gateway (8080)
│   ├── src/main/java/
│   ├── src/main/resources/
│   │   └── application.yml          # Route configuration
│   ├── Dockerfile
│   └── pom.xml
│
├── specs/                           # Specification-Driven Development
│   ├── mission.md                   # Project purpose
│   ├── tech-stack.md               # Technology decisions
│   ├── roadmap.md                  # Implementation phases
│   └── 2026-04-26-phase0-infrastructure/
│       ├── requirements.md
│       ├── plan.md
│       └── validation.md
│
├── grafana/
│   └── provisioning/
│       ├── datasources/
│       │   └── prometheus-datasource.yml
│       └── dashboards/
│           ├── dashboard-provisioner.yml
│           └── system-overview.json
│
├── pom.xml                          # Parent Maven POM
├── docker-compose.yml               # Orchestration
├── prometheus.yml                   # Metrics scraping
├── alert.rules.yml                  # Prometheus alert rules
├── init-db.sql                      # Database initialization
└── README.md                        # This file
```

## 🚀 Quick Start

### Prerequisites
- **Java 21+**
- **Maven 3.8+**
- **Docker & Docker Compose**
- **PostgreSQL** (or use Docker)
- **Git**

### Option 1: Run with Docker Compose (Recommended)

```bash
# Navigate to project root
cd credit-bureau-platform

# Build and start all services
docker-compose up --build

# First run will take 5-10 minutes for Maven build inside containers
# Wait for all services to be healthy
```

**Access Services:**
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761
- **Aggregated Swagger UI**: http://localhost:8080/swagger-ui.html
- **Prometheus**: http://localhost:9090
- **Alertmanager**: http://localhost:9093
- **Zipkin Tracing**: http://localhost:9411
- **Grafana**: http://localhost:3000 (admin/admin)

### Option 2: Run Locally with Maven

#### Step 1: Start supporting services
```bash
# Option A: Start PostgreSQL manually (must be running)
# Or use Docker for just PostgreSQL:
docker run -d \
  -e POSTGRES_USER=creditbureauuser \
  -e POSTGRES_PASSWORD=creditbureaupassword \
  -e POSTGRES_DB=creditbureaudb \
  -v credit-bureau-postgres:/var/lib/postgresql/data \
  -p 5432:5432 \
  postgres:15-alpine

# Run database initialization
psql -h localhost -U creditbureauuser -d creditbureaudb -f init-db.sql
```

#### Step 2: Build entire project
```bash
mvn clean install -DskipTests
```

#### Step 3: Start services in order (in separate terminals)

```bash
# Terminal 1: Eureka Server
cd eureka-server
mvn spring-boot:run

# Terminal 2: Config Server (wait for Eureka to start)
cd config-server
mvn spring-boot:run

# Terminal 3: Customer Service (wait for Config Server to start)
cd customer-service
mvn spring-boot:run

# Terminal 4: Credit Score Service
cd credit-score-service
mvn spring-boot:run

# Terminal 5: Loan Eligibility Service
cd loan-eligibility-service
mvn spring-boot:run

# Terminal 6: Report Service
cd report-service
mvn spring-boot:run

# Terminal 7: API Gateway
cd api-gateway
mvn spring-boot:run
```

#### Step 4: Optional - Start Prometheus & Grafana & Zipkin
```bash
docker run -d -p 9090:9090 -v $(pwd)/prometheus.yml:/etc/prometheus/prometheus.yml prom/prometheus
docker run -d -p 3000:3000 -e GF_SECURITY_ADMIN_PASSWORD=admin grafana/grafana
docker run -d -p 9411:9411 openzipkin/zipkin
```

## 🔌 API Endpoints

### Via API Gateway (Recommended)

#### Customer Service
```bash
# Register a customer
curl -X POST http://localhost:8080/api/v1/customers/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "9876543210",
    "dateOfBirth": "1990-01-15",
    "address": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "100001",
    "pan": "ABCDE1234F",
    "aadhaar": "123456789012"
  }'

# Get customer details
curl http://localhost:8080/api/v1/customers/1
```

#### Credit Score Service
```bash
# Calculate credit score
curl -X POST http://localhost:8080/api/v1/credit-scores/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "totalLoansActive": 2,
    "totalOutstandingDebt": 150000,
    "paymentHistoryMonths": 48,
    "debtToIncomeRatio": 0.35
  }'

# Get credit score
curl http://localhost:8080/api/v1/credit-scores/1
```

#### Loan Eligibility Service
```bash
# Check eligibility
curl -X POST http://localhost:8080/api/v1/eligibility/check \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "loanAmount": 500000,
    "loanTermMonths": 60
  }'

# Get eligibility status
curl http://localhost:8080/api/v1/eligibility/1
```

#### Report Service
```bash
# Generate credit report
curl -X POST http://localhost:8080/api/v1/reports/generate \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1}'

# Get report
curl http://localhost:8080/api/v1/reports/1
```

## 📊 Monitoring & Observability

### Distributed Tracing (Zipkin)
All requests are traced across microservices. Each log entry includes a `traceId` and `spanId`.
- Access Zipkin UI at `http://localhost:9411` to visualize the full journey of a request across the gateway and underlying services.

### Prometheus Metrics
All services expose Prometheus metrics at `/actuator/prometheus`:
- **JVM Metrics**: Memory, garbage collection, threads
- **HTTP Metrics**: Request count, latency, errors
- **Business Metrics**: Credit scores calculated, reports generated, eligibility decisions
- **Database Metrics**: Connection pool, query performance

Access Prometheus:
```
http://localhost:9090/targets
```

### Alerting (Alertmanager)
Prometheus is configured with alerting rules (`alert.rules.yml`) to notify when:
- Services go down
- High error rates are detected (e.g., > 5% 5xx errors)
- High heap memory usage (> 80%)

Access Alertmanager:
```
http://localhost:9093
```

### Grafana Dashboards
Pre-configured dashboards available:

1. **System Overview**
   - JVM Memory Usage
   - CPU Usage
   - HTTP Request Count
   - Request Latency

2. **Service Health**
   - Service Registration Status (Eureka)
   - Uptime per Service
   - Health Check Status

3. **API Performance**
   - Request Count by Service
   - Error Rates
   - Latency P95/P99

Login to Grafana:
```
URL: http://localhost:3000
Username: admin
Password: admin
```

## 🏛️ Microservices Details

### 1. Customer Service (Port 8081)
**Responsibilities:**
- Customer registration with KYC validation
- Customer profile management
- Status management

**Endpoints:**
- `POST /api/v1/customers/register` - Register new customer
- `GET /api/v1/customers/{id}` - Get customer details
- `GET /api/v1/customers` - List all customers
- `PUT /api/v1/customers/{id}/status/{status}` - Update status

### 2. Credit Score Service (Port 8082)
**Responsibilities:**
- Credit score calculation using rule-based engine
- Score history tracking
- Category determination (Excellent, Good, Fair, Poor, No History)

**Scoring Algorithm:**
- Payment History (35%): Based on months of payment records
- Credit Utilization (30%): Debt-to-income ratio
- Loan Diversity (15%): Number of active loans
- Account Age (20%): Account longevity

**Score Range:** 300-900

**Endpoints:**
- `POST /api/v1/credit-scores/calculate` - Calculate score
- `GET /api/v1/credit-scores/{customerId}` - Get score and history

### 3. Loan Eligibility Service (Port 8083)
**Responsibilities:**
- Eligibility decision making based on credit score
- Recommended loan amount and interest rate calculation
- Integration with Credit Score Service via OpenFeign

**Decision Rules:**
| Score Range | Recommendation | Max Loan |
|---|---|---|
| 750-900 | APPROVED | 1,000,000 |
| 670-749 | APPROVED | 500,000 |
| 580-669 | UNDER_REVIEW | 250,000 |
| 300-579 | REJECTED | 0 |

**Endpoints:**
- `POST /api/v1/eligibility/check` - Check eligibility
- `GET /api/v1/eligibility/{customerId}` - Get eligibility status

### 4. Report Service (Port 8084)
**Responsibilities:**
- Bureau-style credit report generation
- Multi-service aggregation via OpenFeign
- Report history tracking

**Endpoints:**
- `POST /api/v1/reports/generate` - Generate report
- `GET /api/v1/reports/{reportId}` - Get report

## 🔐 Communication Patterns

### Synchronous (REST + OpenFeign)
- **Loan Eligibility → Credit Score Service**
- **Report Service → Customer + Credit Score Services**
- Service-to-service via Spring Cloud LoadBalancer

### Service Discovery
- **Eureka Server**: All services register automatically
- **Service Registration**: On startup, before /actuator/health available
- **Health Checks**: Periodic checks every 30 seconds

### Configuration Management
- **Config Server**: Centralized property management
- **Git-Backed**: Configuration stored in Git repository
- **Dynamic Refresh**: Can be updated without restart (future)

## 🗄️ Database Schema

### PostgreSQL Tables (Single Instance)

**Customer Service:**
- `customer` - Stores customer profiles
- `kyc_details` - Know Your Customer information

**Credit Score Service:**
- `credit_profile` - Current credit status
- `credit_history` - Historical score records
- `scoring_rules` - Business rules for calculation

**Loan Eligibility Service:**
- `loan_eligibility` - Eligibility decisions
- `eligibility_rules` - Decision criteria

**Report Service:**
- `credit_report` - Generated reports
- `report_history` - Report version history

All tables include:
- Primary keys (auto-incrementing)
- Indexes on frequently queried columns
- Timestamps (created_date, last_updated)
- Constraints for data integrity

## 🐳 Docker Details

### Image Building
- **Multi-stage build**: Maven in first stage, JDK 17 in second stage
- **Layer optimization**: Only ~300MB final image per service
- **Build time**: ~2-3 minutes per service

### Container Networking
- **Network**: `credit-bureau-network` (bridge)
- **Service discovery**: Via container names (e.g., `customer-service:8081`)
- **Health checks**: 30s interval with 3 retries

### Volume Management
- `postgres_data`: PostgreSQL persistence
- `prometheus_data`: Metrics time-series storage
- `grafana_data`: Grafana configuration

## 📈 Performance Characteristics

### Scalability
- **Horizontal**: Each microservice can be scaled independently
- **Database**: Single PostgreSQL instance (can be sharded per service)
- **Load Balancing**: Client-side via Spring Cloud LoadBalancer

### Resilience Features
- **Service Discovery**: Automatic registration/deregistration
- **Health Checks**: Out-of-the-box with Actuator
- **Fallback**: OpenFeign clients have fallback implementations
- **Graceful Shutdown**: Deregisters from Eureka before shutdown

### Response Times
- Typical API response: **50-200ms**
- Credit score calculation: **100-300ms**
- Report generation: **200-500ms**

## 🔍 Troubleshooting

### Services not starting
```bash
# Check logs
docker-compose logs customer-service
docker-compose logs eureka-server

# Verify database is running
docker ps | grep postgres
```

### Network connectivity issues
```bash
# Verify container network
docker network ls
docker network inspect credit-bureau-network

# Test service connectivity
docker exec api-gateway ping customer-service
```

### Database connection errors
```bash
# Check PostgreSQL
docker exec credit-bureau-postgres psql -U creditbureauuser -d creditbureaudb -c "\dt"

# Re-initialize database
docker exec credit-bureau-postgres psql -U creditbureauuser -d creditbureaudb -f /docker-entrypoint-initdb.d/init.sql
```

### Prometheus not scraping metrics
Check prometheus.yml targets at: http://localhost:9090/targets

All targets should show as "UP" (green)

## 📚 Technology Stack

| Component | Technology | Version |
|---|---|---|
| Language | Java | 21 |
| Framework | Spring Boot | 3.2.4 |
| Cloud Framework | Spring Cloud | 2023.0.x |
| Service Discovery | Netflix Eureka | 2.x |
| API Gateway | Spring Cloud Gateway | 2023.0.x |
| Configuration | Spring Cloud Config | 2023.0.x |
| Inter-Service Calls | OpenFeign | 4.x |
| Database | PostgreSQL | 15 |
| ORM | Hibernate + JPA | 6.x |
| Build Tool | Maven | 3.8+ |
| Container | Docker | 20.10+ |
| Orchestration | Docker Compose | 3.8 |
| Metrics | Micrometer + Prometheus | Latest |
| Tracing | Zipkin + Micrometer | Latest |
| Visualization | Grafana | Latest |
| API Documentation | SpringDoc OpenAPI | 2.1.x |

## 🎓 SDD Methodology

This project was built following **Spec-Driven Development** principles:

1. **specs/mission.md** - Project charter and goals
2. **specs/tech-stack.md** - Technology decisions documented
3. **specs/roadmap.md** - Implementation phases with checkboxes
4. **specs/YYYY-MM-DD-feature/** - Feature specifications with requirements, plan, and validation

Each implementation follows its corresponding specification, ensuring:
-  Clear intent and requirements capture
- Consistent architecture across services
- Traceability from spec to implementation
- Quality validation and testing criteria

## 📝 License

MIT License - See LICENSE file for details

## 🤝 Contributing

1. Follow specifications in `specs/` directory
2. Maintain Java 21 compatibility
3. Write comprehensive tests
4. Document API changes in Swagger
5. Update metrics and monitoring configs

## 📞 Support

For issues or questions, refer to:
- Architecture: `specs/ARCHITECTURE.md`
- Setup: `specs/SETUP.md`
- API Documentation: Swagger UI at each service

---

**Built with ❤️ following Enterprise Architecture Best Practices**