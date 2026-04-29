# Credit Bureau Platform - Architecture Documentation

## High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                        CLIENT APPLICATION                           │
│                     (Browser / Mobile / API Client)                 │
└──────────────────────────────┬──────────────────────────────────────┘
                               │
                               ▼
┌──────────────────────────────────────────────────────────────────────┐
│                    API GATEWAY (Spring Cloud Gateway)               │
│                              (8080)                                  │
│  • Route Management    • Request Filtering   • Load Balancing       │
└──────────────┬──────────────┬──────────────┬──────────────┬─────────┘
               │              │              │              │
        ┌──────▼──┐    ┌─────▼──────┐  ┌───▼──────────┐  ┌─▼──────────┐
        │Customer │    │  Credit    │  │ Loan         │  │Report      │
        │Service  │    │  Score     │  │Eligibility   │  │Service     │
        │ :8081   │    │  Service   │  │Service :8083 │  │:8084       │
        │         │    │   :8082    │  │              │  │            │
        └┬────────┘    └──┬─────────┘  └──┬───────────┘  └┬───────────┘
         │                │               │               │
         │          ┌──────┼───────────┐   │               │
         │          │ Feign Clients   │   │               │
         │          │ (Service-2-Svc) │   │               │
         │          └────────────────┬┴───┴─────┬─────────┘
         │                           │ (calls)  │
         └──────────────┬────────────┴──────────┘
                        │
                        ▼
                ┌────────────────┐
                │   PostgreSQL   │
                │   Database     │
                │    (5432)      │
                └────────────────┘
```

## Service-to-Service Communication

### Synchronous (OpenFeign)
```
Customer Service  ←─→  (HTTP/LoadBalancer)  ←─→  Eureka Registry
      ↓
Database

Loan Eligibility  ←─→  (HTTP/LoadBalancer)  ←─→  Credit Score Service
      ↓                                                    ↓
Database                                              Database

Report Service    ←─→  (HTTPs/OpenFeign)  ←─→  Customer + Credit Score
      ↓                                           Services (via Eureka)
Database
```

### Service Discovery Flow
```
1. Service Startup
   ├─ Service reads application.yml (config-server)
   ├─ Service starts embedded server
   ├─ Service registers with Eureka
   └─ /actuator/health endpoint available

2. Client Request
   ├─ Request arrives at API Gateway
   ├─ Gateway queries Eureka for service instances
   ├─ Gateway routes to available instance (load balanced)
   └─ Response returned to client

3. Health Monitoring
   ├─ Eureka checks /actuator/health every 30s
   ├─ Unhealthy services marked as DOWN
   ├─ Unhealthy services removed from registry after 90s
   └─ New instances auto-registered
```

## Data Flow Examples

### Example 1: Register Customer and Calculate Credit Score

```
1. POST /api/v1/customers/register
   ├─ API Gateway routes to Customer Service
   ├─ Customer Service validates input
   ├─ Creates Customer entity
   ├─ Saves to PostgreSQL
   └─ Returns CustomerResponseDTO

2. POST /api/v1/credit-scores/calculate
   ├─ API Gateway routes to Credit Score Service
   ├─ Credit Score Service calculates score (rule-based)
   ├─ Creates CreditProfile and CreditHistory entities
   ├─ Saves to PostgreSQL
   └─ Returns CreditScoreResponseDTO with history
```

### Example 2: Check Loan Eligibility

```
1. POST /api/v1/eligibility/check
   ├─ API Gateway routes to Loan Eligibility Service
   ├─ Service receives customerId and loan details
   ├─ Calls Credit Score Service via OpenFeign
   │  └─ Loan Eligibility Client → Service Discovery (Eureka)
   │     └─ Eureka returns Credit Score Service instances
   │        └─ OpenFeign client calls Credit Score Service
   ├─ Evaluates eligibility rules based on score
   ├─ Creates LoanEligibility entity
   ├─ Saves to PostgreSQL
   └─ Returns EligibilityResponseDTO with decision
```

### Example 3: Generate Credit Report

```
1. POST /api/v1/reports/generate
   ├─ API Gateway routes to Report Service
   ├─ Report Service receives customerId
   ├─ Calls Customer Service via OpenFeign
   │  └─ Gets customer details
   ├─ Calls Credit Score Service via OpenFeign
   │  └─ Gets credit score and category
   ├─ Aggregates data into formatted report
   ├─ Creates CreditReport entity
   ├─ Saves to PostgreSQL
   └─ Returns ReportResponseDTO with content
```

## Database Schema

### Multi-Master Service Design

```
PUBLIC SCHEMA (Shared Database)
├── customer               # Customer Service data
│   ├── id (PK)
│   ├── email (UNIQUE)
│   ├── firstName
│   ├── lastName
│   ├── pan (UNIQUE)
│   ├── aadhaar (UNIQUE)
│   ├── status
│   ├── onboarding_date
│   └── last_updated
│
├── credit_profile         # Credit Score Service data
│   ├── id (PK)
│   ├── customer_id (FK)
│   ├── current_score (300-900)
│   ├── category
│   ├── total_loans_active
│   ├── total_outstanding_debt
│   ├── payment_history_months
│   ├── debt_to_income_ratio
│   ├── profile_created_date
│   └── last_score_update_date
│
├── credit_history         # Historical scores
│   ├── id (PK)
│   ├── customer_id (FK)
│   ├── score_at_time
│   ├── category_at_time
│   ├── change_reason
│   └── record_date
│
├── loan_eligibility       # Loan Eligibility Service data
│   ├── id (PK)
│   ├── customer_id
│   ├── status (APPROVED/REJECTED/UNDER_REVIEW)
│   ├── decision
│   ├── reason
│   ├── recommended_loan_amount
│   ├── recommended_interest_rate
│   ├── evaluation_date
│   └── last_updated
│
├── credit_report          # Report Service data
│   ├── id (PK)
│   ├── customer_id (FK)
│   ├── report_content (TEXT)
│   ├── credit_score
│   ├── eligibility_status
│   ├── generated_date
│   └── last_updated
│
└── (rules and configuration tables)
    ├── scoring_rules
    ├── eligibility_rules
    └── report_history
```

## Microservices Architecture Patterns

### 1. Service Discovery Pattern (Eureka)
- **Purpose**: Dynamic service location and health monitoring
- **Implementation**: Netflix Eureka Server
- **Benefits**: 
  - No hardcoded service URLs
  - Automatic instance discovery
  - Health checks
  - Load balancing

### 2. API Gateway Pattern
- **Purpose**: Single entry point for all clients
- **Implementation**: Spring Cloud Gateway
- **Routes**: 
  - `/api/v1/customers/**` → Customer Service
  - `/api/v1/credit-scores/**` → Credit Score Service
  - `/api/v1/eligibility/**` → Loan Eligibility Service
  - `/api/v1/reports/**` → Report Service

###3. Feign Client Pattern (Service-to-Service)
- **Purpose**: Declarative HTTP client for service calls
- **Implementation**: Spring Cloud OpenFeign
- **Features**:
  - Service discovery integration
  - Automatic load balancing
  - Fallback implementations
  - Retry logic

### 4. Database per Service (Logical Separation)
- **Current**: Single PostgreSQL with logical schema separation
- **Future**: Split into separate databases per service
- **Benefits**: 
  - Service autonomy
  - Independent scaling
  - Technology flexibility

### 5. Configuration Management Pattern
- **Purpose**: Centralized property management
- **Implementation**: Spring Cloud Config Server
- **Benefits**:
  - No hardcoded config
  - Environment-specific settings
  - Dynamic refresh (future)

## Exception Handling Strategy

### Global Exception Handler Architecture
```
@RestControllerAdvice
├── CustomerNotFoundException (404)
│   └── Handled by globalExceptionHandler
├── InvalidCustomerException (400)
│   └── Handled by globalExceptionHandler
├── CreditScoreCalculationException (500)
│   └── Handled by globalExceptionHandler
├── EligibilityCheckException (500)
│   └── Handled by globalExceptionHandler
├── ReportGenerationException (500)
│   └── Handled by globalExceptionHandler
└── Generic Exception (500)
    └── Logged and wrapped

ErrorResponseDTO
├── timestamp: ISO_DATE_TIME
├── status: HTTP_STATUS_CODE
├── error: Error Category
├── message: Error Message
├── path: Request Path
└── details: Stack trace (if available)
```

## DTO Pattern

### Request/Response Separation
```
HttpRequest
└─ RequestDTO (with validation annotations)
   ├── @NotNull
   ├── @NotBlank
   ├── @Email
   ├── @Pattern
   └── Validated in @RestController

Business Logic
└─ Entity (JPA/Hibernate)
   ├── Database mapping
   ├── Relationships
   ├── Lifecycle annotations
   └── Internal representation

HttpResponse
└─ ResponseDTO (no validation)
   ├── Subset of entity fields
   ├── Additional computed fields
   ├── Clean API contract
   └── Decoupled from persistence

Benefits:
├── API stability (contract independence)
├── Security (don't expose internal structure)
├── Flexibility (transform data on output)
└── Versioning support (forward/backward compatibility)
```

## Monitoring & Observability

### Metrics Collection Flow
```
Service Instance
├─ JVM Metrics Recorder (Micrometer)
│  ├── Memory usage
│  ├── GC events
│  └── Thread counts
├─ HTTP Metrics Recorder
│  ├── Request count
│  ├── Response time
│  └── Error rate
└─ Custom Business Metrics
   ├── Scores calculated
   ├── Eligibility decisions
   └── Reports generated

/actuator/prometheus endpoint
├─ Exposes metrics in Prometheus format
├─ Polled by Prometheus server every 15 seconds
└──── Prometheus Time-Series Database

Prometheus
├─ Stores metric time-series data
├─ Evaluates alert rules
└── Query interface

Grafana
├─ Queries Prometheus
├─ Builds dashboards
└─ Visualizes metrics
```

### Key Metrics

| Metric | Source | Usage |
|--------|--------|-------|
| `jvm_memory_used_bytes` | Micrometer | Memory usage tracking |
| `jvm_gc_pause_seconds` | Micrometer | GC pause analysis |
| `process_cpu_usage` | Micrometer | CPU consumption |
| `http_server_requests_seconds_count` | Micrometer | Traffic volume |
| `http_server_requests_seconds` | Micrometer | Latency tracking |
| `spring_cloud_gateway_requests_pending` | Gateway | Queue depth |
| `eureka_server_registry_size` | Eureka | Service count |

## Deployment Architecture

### Docker Compose Stack

```
Container Orchestration (docker-compose)
├── PostgreSQL Container
│   ├─ Image: postgres:15-alpine
│   ├─ Volume: postgres_data
│   ├─ Port: 5432 (internal network)
│   └─ Health check: pg_isready
│
├── Eureka Server Container
│   ├─ Image: openjdk:17-jdk-slim
│   ├─ Port: 8761
│   ├─ Health check: /eureka
│   └─ Depends on: postgres
│
├── Config Server Container
│   ├─ Image: openjdk:17-jdk-slim
│   ├─ Port: 8888
│   ├─ Health check: /health
│   └─ Depends on: eureka-server
│
├── Service Containers (×4)
│   ├─ customer-service:8081
│   ├─ credit-score-service:8082
│   ├─ loan-eligibility-service:8083
│   └─ report-service:8084
│   All Depend on: postgres, eureka, config-server
│
├── API Gateway Container
│   ├─ Image: openjdk:17-jdk-slim
│   ├─ Port: 8080 (exposed)
│   └─ Depends on: all services
│
├── Prometheus Container
│   ├─ Image: prom/prometheus:latest
│   ├─ Port: 9090 (exposed)
│   ├─ Volume: prometheus.yml, prometheus_data
│   └─ Scrapes: all services every 15s
│
└── Grafana Container
    ├─ Image: grafana/grafana:latest
    ├─ Port: 3000 (exposed)
    ├─ Volume: grafana_data
    ├─ Datasource: Prometheus
    └─ Admin: admin/admin

Network: credit-bureau-network (bridge)
```

## Resilience & Fault Tolerance

### Service Failure Scenarios

#### Scenario 1: Credit Score Service Down
```
Request Flow:
1. Loan Eligibility Service calls Credit Score Service
2. Feign Client calls fails (no healthy instances in Eureka)
3. Fallback method triggered
4. Returns default credit score (FAIR category)
5. Eligibility decision proceeds with default
6. Request succeeds (degraded service)

Result: Graceful degradation, no cascading failure
```

#### Scenario 2: PostgreSQL Connection Lost
```
1. First request fails with connection timeout
2. HikariCP marks connection as invalid
3. Automatic retry on next request
4. If database is down, service health = DOWN
5. Eureka removes service from registry after 90s
6. API Gateway stops routing to unhealthy service
7. Error response to client after repeated failures

Result: Bounded failure, prevents stuck connections
```

#### Scenario 3: Eureka Server Down
```
1. Services continue operating with cached registry
2. New requests cannot discover services
3. Fallback to localhost (unlikely to work)
4. Circuit breaker opens after threshold
5. New requests fail fast

Result: Services isolated but continue running locally
```

## Security Considerations

### Current Implementation (Basic)
- No authentication/authorization
- All endpoints public
- Request validation via DTO annotations
- Input sanitization at persistence layer

### Future Enhancements
- JWT token-based authentication
- OAuth2 integration
- API rate limiting
- Request signing
- TLS/SSL for service-to-service

## Performance Optimization

### Current Optimizations
- Connection Pooling: HikariCP (20-30 connections)
- Request Batching: Batch inserts where possible
- Caching: Spring Cache (can be enabled)
- Index Strategy: Indexes on FK and frequently queried columns
- Async Processing: CompletableFuture (available)

### Potential Improvements
- Response caching at Gateway
- Query result caching
- Distributed caching (Redis/Memcached)
- Database read replicas
- Service replication
- Message queue for async operations

---

**For operational procedures, see SETUP_GUIDE.md**

