# Validation: Project Setup & Infrastructure

## Definition of Done
All of the following must be satisfied before merging Phase 0:

## Automated Tests
- [x] Parent pom.xml compiles without errors
- [x] All module pom.xml files have valid XML syntax
- [x] Dependency versions resolve correctly (mvn dependency:tree succeeds)
- [x] Java compiler settings work (source/target 17)

## Manual Verification: Maven Build

### Verify Build
```bash
cd credit-bureau-platform
mvn clean install -DskipTests
```
**Expected**: All modules build successfully

### Verify Dependencies
```bash
mvn dependency:tree
```
**Expected**: No conflicts, all versions correct

---

## Manual Verification: Eureka Server

### Build and Run Eureka Server
```bash
mvn clean install -DskipTests
cd eureka-server
mvn spring-boot:run
```
**Expected**:
- Starts on port 8761
- No errors in startup logs
- Can access http://localhost:8761/eureka/apps (should show empty apps list)

### Verify Eureka UI
```
http://localhost:8761/
```
**Expected**:
- Eureka Dashboard loads
- Shows "Instances currently registered with Eureka"
- No instances registered yet (expected for Phase 0)

---

## Manual Verification: Config Server

### Build and Run Config Server
```bash
cd config-server
mvn spring-boot:run
```
**Expected**:
- Starts on port 8888
- No errors in startup logs

### Verify Config Server
```bash
curl http://localhost:8888/application/default
```
**Expected**:
- Returns JSON with configuration
- Or returns 404 if no config files yet (acceptable for Phase 0)

---

## Manual Verification: PostgreSQL via Docker

### Start PostgreSQL Container
```bash
docker-compose up postgres
```
**Expected**:
- PostgreSQL starts on port 5432
- No connection errors

### Connect to PostgreSQL
```bash
psql -h localhost -U creditbureauuser -d creditbureaudb -c "\dt"
```
**Expected**:
- Connection successful
- Shows tables from init-db.sql (customer, kyc_details, credit_profile, etc.)

---

## Manual Verification: Docker Compose Full Stack

### Start All Services
```bash
docker-compose up --build
```
**Expected**:
- All services start without errors:
  - PostgreSQL (5432)
  - Eureka Server (8761)
  - Config Server (8888)
  - Prometheus (9090)
  - Grafana (3000)
- Services are healthy and can communicate

### Verify Services via Docker
```bash
docker-compose ps
```
**Expected**: All containers in "Up" state

### Verify Network Connectivity
```bash
docker exec eureka-server curl -s http://postgres:5432
docker exec prometheus curl -s http://eureka-server:8761/eureka
```
**Expected**: Services can reach each other via container names

---

## Manual Verification: Eureka Server Registration in Docker

### Access Eureka UI via Docker
```
http://localhost:8761/
```
**Expected**: Dashboard accessible

### Check Eureka Service Stats
```bash
curl -s http://localhost:8761/eureka/apps | jq '.applications'
```
**Expected**: Service registry available (may be empty in Phase 0)

---

## Manual Verification: Prometheus

### Access Prometheus UI
```
http://localhost:9090
```
**Expected**:
- Prometheus UI loads
- Status → Targets shows scrape configs
- At minimum, localhost targets defined

### Check Prometheus Scrape Status
```
http://localhost:9090/api/v1/targets
```
**Expected**: Target definitions match prometheus.yml

---

## Manual Verification: Grafana

### Access Grafana UI
```
http://localhost:3000
```
**Expected**:
- Grafana login page loads
- Default credentials work (admin/admin or custom-set)

### Verify Prometheus Datasource
- Login to Grafana
- Navigate to Configuration → Data Sources
- **Expected**: Prometheus datasource configured and working (green checkmark)

### Verify Dashboards
- Navigate to Dashboards
- **Expected**: At least 3 dashboards exist:
  - System Overview
  - Service Health
  - API Performance
- All can be opened without errors

---

## Manual Verification: Database Schemas

### Connect to DB and Verify Tables
```bash
psql -h localhost -U creditbureauuser -d creditbureaudb
```

```sql
\dt
```
**Expected**: Tables exist:
- public.customer
- public.kyc_details
- public.credit_profile
- public.credit_history
- public.scoring_rules
- public.loan_eligibility
- public.eligibility_rules
- public.credit_report
- public.report_history

```sql
\d public.customer
```
**Expected**: Schema matches design (id, name, email, phone, onboarding_date, status, etc.)

---

## Manual Verification: Documentation

### README.md Exists and Contains
**File**: credit-bureau-platform/README.md
**Expected content**:
- Project overview
- Technology stack summary
- Architecture description
- Prerequisites
- Local development setup steps
- Docker setup steps
- Service URLs (ports)
- Accessing Eureka, Prometheus, Grafana
- Roadmap overview

### ARCHITECTURE.md Exists and Contains
**File**: credit-bureau-platform/ARCHITECTURE.md
**Expected content**:
- Service descriptions
- Communication patterns
- Data flow
- Deployment architecture

---

## Checklist for Merge

- [ ] `mvn clean install -DskipTests` passes
- [ ] Eureka Server starts on 8761 and shows dashboard
- [ ] Config Server starts on 8888
- [ ] PostgreSQL container runs with all schemas initialized
- [ ] Docker Compose `up --build` starts all services without errors
- [ ] Eureka, Prometheus, and Grafana UIs are accessible
- [ ] Prometheus scrape targets configured
- [ ] Grafana dashboards defined and accessible
- [ ] Database tables verified via psql
- [ ] README.md and ARCHITECTURE.md complete and accurate
- [ ] No hardcoded credentials (use environment variables)
- [ ] All configuration externalized (docker-compose.yml, application.yml files)

## Success Criteria
Phase 0 is complete when:
1. All infrastructure services start successfully via Docker Compose
2. All services are discoverable and healthy
3. Prometheus collects metrics from at least Eureka and Config Server
4. Grafana visualizes those metrics
5. PostgreSQL database is initialized with all schemas
6. Complete documentation is in place for onboarding developers
7. Project structure is ready for Phase 1 microservices development

