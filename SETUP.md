# Setup Guide - Credit Bureau Platform

## Quick Start (Docker Compose - Recommended)

### Prerequisites
- Docker Desktop installed and running
- 8+ GB available RAM
- Modern CPU (Intel/AMD)

### Step 1: Start All Services

```bash
cd credit-bureau-platform
docker-compose up --build
```

**Wait until all containers show as healthy** (usually 2-5 minutes after build completes)

### Step 2: Verify Services

```bash
# Check all containers are running
docker ps

# Expected output:
# - postgres (healthy)
# - eureka-server (healthy)
# - config-server (healthy)
# - customer-service (healthy)
# - credit-score-service (healthy)
# - loan-eligibility-service (healthy)
# - report-service (healthy)
# - api-gateway (healthy)
# - prometheus (UP)
# - grafana (UP)
```

### Step 3: Access Services

| Service | URL | Notes |
|---------|-----|-------|
| API Gateway | http://localhost:8080 | Main entry point |
| Eureka Dashboard | http://localhost:8761 | Service registry |
| Customer Service Swagger | http://localhost:8081/swagger-ui.html | API docs |
| Credit Score Swagger | http://localhost:8082/swagger-ui.html | API docs |
| Eligibility Swagger | http://localhost:8083/swagger-ui.html | API docs |
| Report Swagger | http://localhost:8084/swagger-ui.html | API docs |
| Prometheus | http://localhost:9090 | Metrics UI |
| Grafana | http://localhost:3000 | Dashboards (admin/admin) |

---

## Local Development Setup

### Prerequisites
- Java 17+ JDK
- Maven 3.8+
- PostgreSQL 14+
- Git

### Step 1: Install PostgreSQL

#### Windows
```bash
# Using Chocolatey
choco install postgresql

# Or download from:
# https://www.postgresql.org/download/windows/
```

#### macOS
```bash
brew install postgresql@14
brew services start postgresql
```

#### Linux (Ubuntu)
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib

# Start service
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

### Step 2: Setup Database

```bash
# Connect to PostgreSQL
psql -U postgres

# Create user
CREATE USER creditbureauuser WITH PASSWORD 'creditbureaupassword';

# Create database
CREATE DATABASE creditbureaudb OWNER creditbureauuser;

# Grant privileges
GRANT ALL PRIVILEGES ON DATABASE creditbureaudb TO creditbureauuser;

# Grant schema privileges
\c creditbureaudb
GRANT ALL PRIVILEGES ON SCHEMA public TO creditbureauuser;

# Exit
\q
```

### Step 3: Initialize Database Schema

```bash
# From project root
psql -h localhost -U creditbureauuser -d creditbureaudb -f init-db.sql

# Enter password: creditbureaupassword
# On success: Command completed
```

### Step 4: Build Project

```bash
cd credit-bureau-platform

# Full build
mvn clean install -DskipTests

# Or skip tests for faster build
mvn clean package -DskipTests
```

### Step 5: Start Services (in separate terminals)

#### Terminal 1: Eureka Server
```bash
cd eureka-server
mvn spring-boot:run

# Wait for log:
# Started EurekaServerApplication in X seconds
```

#### Terminal 2: Config Server (wait 10 seconds after Eureka starts)
```bash
cd config-server
mvn spring-boot:run

# Wait for log:
# Started ConfigServerApplication in X seconds
```

#### Terminal 3: Customer Service (wait 5 seconds after Config Server)
```bash
cd customer-service
mvn spring-boot:run

# Wait for registrations in Eureka dashboard
```

#### Terminal 4: Credit Score Service
```bash
cd credit-score-service
mvn spring-boot:run
```

#### Terminal 5: Loan Eligibility Service
```bash
cd loan-eligibility-service
mvn spring-boot:run
```

#### Terminal 6: Report Service
```bash
cd report-service
mvn spring-boot:run
```

#### Terminal 7: API Gateway
```bash
cd api-gateway
mvn spring-boot:run

# Ready when started
```

### Step 6: Start Monitoring (Optional)

#### Terminal 8: Prometheus
```bash
docker run --name prometheus \
  -p 9090:9090 \
  -v $(pwd)/prometheus.yml:/etc/prometheus/prometheus.yml \
  prom/prometheus
```

#### Terminal 9: Grafana
```bash
docker run --name grafana \
  -p 3000:3000 \
  -e GF_SECURITY_ADMIN_PASSWORD=admin \
  grafana/grafana
```

---

## Verification Checklist

### ✅ Services Started
- [ ] Eureka Server running on 8761
- [ ] Config Server running on 8888
- [ ] Customer Service running on 8081
- [ ] Credit Score Service running on 8082
- [ ] Loan Eligibility Service running on 8083
- [ ] Report Service running on 8084
- [ ] API Gateway running on 8080

### ✅ Service Registration
```bash
# Check Eureka dashboard
curl http://localhost:8761/eureka/apps | grep -o "instance>" | wc -l
# Should show at least 6 services

# Or visit:
http://localhost:8761
```

### ✅ Database Connected
```bash
# Check customer table was created
psql -h localhost -U creditbureauuser -d creditbureaudb -c "\dt"

# Should show tables like:
# - public | customer | table
# - public | credit_profile | table
```

### ✅ API Gateway Working
```bash
# Test health endpoint
curl http://localhost:8080/api/v1/customers/health
```

### ✅ Prometheus Collecting Metrics
```
http://localhost:9090/targets
# All targets should show "UP"
```

---

## Test Data Creation

### Create Sample Customer

```bash
curl -X POST http://localhost:8080/api/v1/customers/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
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

# Save the returned customer ID (e.g., 1)
```

### Calculate Credit Score

```bash
curl -X POST http://localhost:8080/api/v1/credit-scores/calculate \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "totalLoansActive": 2,
    "totalOutstandingDebt": 150000,
    "paymentHistoryMonths": 48,
    "debtToIncomeRatio": 0.35
  }'
```

### Check Eligibility

```bash
curl -X POST http://localhost:8080/api/v1/eligibility/check \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": 1,
    "loanAmount": 500000,
    "loanTermMonths": 60
  }'
```

### Generate Report

```bash
curl -X POST http://localhost:8080/api/v1/reports/generate \
  -H "Content-Type: application/json" \
  -d '{"customerId": 1}'
```

---

## Troubleshooting

### Services Not Starting

**Issue**: `Connection refused`

**Solution**:
```bash
# Ensure database is running
sudo service postgresql status

# For Docker PostgreSQL:
docker ps | grep postgres

# Verify connection
psql -h localhost -U creditbureauuser -d creditbureaudb -c "SELECT 1"
```

### Eureka Shows No Instances

**Issue**: Services not registering with Eureka

**Solution**:
```bash
# Check service logs for Eureka connection errors
grep -i "eureka" eureka-server/*.log

# Verify Eureka is accessible
curl http://localhost:8761/eureka/apps

# Restart all services:
# 1. Kill all services (Ctrl+C in terminals)
# 2. Verify Eureka still running
# 3. Restart services one by one, waiting 10 seconds between each
```

### Database Connection Errors

**Issue**: `Connection timeout` or `Authentication failed`

**Solution**:
```bash
# Verify PostgreSQL is running
psql -h localhost -U creditbureauuser -d creditbureaudb -c "\dt"

# Check database exists
psql -h localhost -U creditbureauuser -l | grep creditbureaudb

# Re-run initialization
psql -h localhost -U creditbureauuser -d creditbureaudb -f init-db.sql
```

### API Gateway Not Routing

**Issue**: 404 errors from gateway

**Solution**:
```bash
# Check gateway routes
curl http://localhost:8080/actuator/gateway/routes | jq

# Verify services are registered in Eureka
curl http://localhost:8761/eureka/apps | jq

# Restart gateway
# Kill and restart api-gateway service
```

### Memory Issues

**Issue**: `OutOfMemory` errors

**Solution**:
```bash
# Increase JVM memory
export MAVEN_OPTS="-Xmx2048m -Xms1024m"

# For Docker Compose:
# In docker-compose.yml, add environment:
# environment:
#   - _JAVA_OPTIONS=-Xmx1024m -Xms512m
```

### Port Already in Use

**Issue**: `Address already in use`

**Solution**:
```bash
# Linux/macOS: Find and kill process
lsof -ti:8080 | xargs kill -9
lsof -ti:5432 | xargs kill -9

# Windows: Find and terminate
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

---

## Development Tips

### Enable Hot Reload (Optional)

```bash
# Add to pom.xml in each service:
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>

# In IDE, enable "Build project automatically"
# Changes auto-reload while service is running
```

### View Service Logs

```bash
# Follow logs from specific service
tail -f logs/customer-service.log

# For Docker:
docker-compose logs -f customer-service

# With timestamps
docker-compose logs -f --timestamps customer-service
```

### Database Queries

```bash
# Connect to database
psql -h localhost -U creditbureauuser -d creditbureaudb

# Common queries
SELECT * FROM customer;
SELECT * FROM credit_profile;
SELECT * FROM loan_eligibility;
SELECT * FROM credit_report;

# Count records
SELECT COUNT(*) FROM customer;
```

---

## Performance Tuning

### Database Connection Pool
Edit `application.yml`:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 30
      minimum-idle: 10
      connection-timeout: 20000
```

### JVM Tuning
```bash
export MAVEN_OPTS="-Xmx2048m -Xms1024m -XX:+UseG1GC"
```

### Spring Boot Properties
```yaml
server:
  tomcat:
    threads:
      max: 200
      min-spare: 10
    accept-count: 100
```

---

## Cleanup

### Stop All Services (Docker)
```bash
docker-compose down

# Remove volumes (careful - deletes data!)
docker-compose down -v
```

### Stop All Services (Local)
```bash
# In each terminal: Ctrl+C

# Stop PostgreSQL
sudo systemctl stop postgresql
```

### Clean Build Artifacts
```bash
mvn clean

# Remove all
rm -rf target/
```

---

## Next Steps

1. Review API documentation in Swagger UI
2. Explore dashboards in Grafana
3. Monitor metrics in Prometheus
4. Create more test data
5. Examine logs for insights

For architecture details, see `ARCHITECTURE.md`
For API specifications, see `README.md`

