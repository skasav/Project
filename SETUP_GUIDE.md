# Credit Bureau Platform — Complete Setup Guide

## What This Project Is
A microservices-based credit scoring platform built with Spring Boot and Spring Cloud.
It simulates a credit bureau (like CIBIL/TransUnion) with customer management,
credit scoring, loan eligibility, and report generation.

---

## Architecture

```
Client → API Gateway (8080)
              ├── Customer Service     (8081)
              ├── Credit Score Service (8082)
              ├── Loan Eligibility     (8083)
              └── Report Service       (8084)

Infrastructure:
  Eureka Server   (8761)  — Service discovery
  Config Server   (8888)  — Centralized config

Monitoring:
  Prometheus      (9090)  — Metrics collection
  Grafana         (3000)  — Dashboards
```

---

## Prerequisites

Install these before anything else:

| Tool | Version | Download |
|------|---------|----------|
| Java (Amazon Corretto) | 21 LTS | https://aws.amazon.com/corretto/ |
| Maven | 3.8+ | https://maven.apache.org/download.cgi |
| PostgreSQL | 14+ | https://www.postgresql.org/download/ |
| Docker Desktop | Latest | https://www.docker.com/products/docker-desktop |
| IntelliJ IDEA | Any | https://www.jetbrains.com/idea/ |

> IMPORTANT: Use Java 21 specifically. Java 25 causes build failures with Spring Boot 3.2.x.

---

## One-Time Setup

### Step 1 — Configure IntelliJ to use Java 21

1. `File` → `Project Structure` → `Project` → `SDK` → select **Corretto-21**
2. `File` → `Settings` → `Build, Execution, Deployment` → `Build Tools` → `Maven` → `Runner` → `JRE` → select **Corretto-21**

### Step 2 — Build the project

Open IntelliJ terminal or CMD in the project root:
```
mvn clean install -DskipTests
```
All 9 modules should show BUILD SUCCESS.

### Step 3 — Setup PostgreSQL database

Open **pgAdmin 4** → connect as `postgres` → open Query Tool → run each line separately:

```sql
CREATE USER creditbureauuser WITH PASSWORD 'creditbureaupassword';
```
```sql
CREATE DATABASE creditbureaudb OWNER creditbureauuser;
```
```sql
GRANT ALL PRIVILEGES ON DATABASE creditbureaudb TO creditbureauuser;
```

Then switch connection to `creditbureaudb` → open Query Tool → File → Open:
- First run `init-db.sql`  — creates all tables
- Then run `seed-data.sql` — inserts 8 customers + sample data

### Step 4 — Configure Prometheus

Open `prometheus.yml` and replace `YOUR_LOCAL_IP` with your machine's IP.

Find your IP:
- Windows: run `ipconfig` → look for IPv4 Address under Wi-Fi adapter
- Mac/Linux: run `ifconfig` → look for inet under en0

Example: replace `YOUR_LOCAL_IP` with `192.168.1.11`

### Step 5 — Start Prometheus and Grafana (Docker)

Make sure Docker Desktop is running first, then in CMD:

```bash
docker run -d --name prometheus -p 9090:9090 -v "FULL_PATH_TO_PROJECT\prometheus.yml:/etc/prometheus/prometheus.yml" prom/prometheus
```
```bash
docker run -d --name grafana -p 3000:3000 -e GF_SECURITY_ADMIN_PASSWORD=admin grafana/grafana
```

Replace `FULL_PATH_TO_PROJECT` with your actual project path.
Example: `C:\Users\shubh\Downloads\New folder (4)\Project\prometheus.yml`

---

## Every Time You Start the Project

### Step 1 — Start Docker Desktop
Wait for the whale icon in taskbar to stop animating (~30 seconds).

### Step 2 — Start Prometheus and Grafana
```bash
docker start prometheus
docker start grafana
```

### Step 3 — Start Java services in IntelliJ (IN THIS ORDER)

Open each main class and click the green ▶ Run button.
Wait for "Started XxxApplication" in console before starting the next.

| Order | Service | Main Class | Port |
|-------|---------|-----------|------|
| 1 | Eureka Server | `EurekaServerApplication` | 8761 |
| 2 | Config Server | `ConfigServerApplication` | 8888 |
| 3 | Customer Service | `CustomerServiceApplication` | 8081 |
| 3 | Credit Score Service | `CreditScoreServiceApplication` | 8082 |
| 3 | Loan Eligibility | `LoanEligibilityServiceApplication` | 8083 |
| 3 | Report Service | `ReportServiceApplication` | 8084 |
| 4 | API Gateway | `ApiGatewayApplication` | 8080 |

> Services 3 (the 4 business services) can all be started at the same time.
> Wait for Eureka and Config to fully start first.

### Step 4 — Verify everything is running

Open http://localhost:8761 — all 5 services should show UP in Eureka dashboard.

---

## Accessing the Platform

### Dev Portal (start here)
Open `dev-portal.html` in your browser — has all clickable links.

### API Gateway (main entry point)
```
http://localhost:8080/api/v1/customers
http://localhost:8080/api/v1/credit-scores/1
http://localhost:8080/api/v1/eligibility/1
http://localhost:8080/api/v1/reports/1
```

### Swagger UI (API documentation + testing)
```
http://localhost:8081/swagger-ui.html  — Customer Service
http://localhost:8082/swagger-ui.html  — Credit Score Service
http://localhost:8083/swagger-ui.html  — Loan Eligibility Service
http://localhost:8084/swagger-ui.html  — Report Service
```

### Infrastructure
```
http://localhost:8761  — Eureka Dashboard (service registry)
http://localhost:8080/actuator/health   — Gateway health
http://localhost:8080/actuator/gateway/routes — All routes
```

### Monitoring
```
http://localhost:9090         — Prometheus
http://localhost:9090/targets — Check all services are UP (green)
http://localhost:3000         — Grafana (admin / admin)
```

---

## Grafana Dashboard Setup (one-time)

### Add Prometheus data source
1. Grafana → `Connections` → `Data sources` → `Add data source`
2. Select **Prometheus**
3. URL: `http://host.docker.internal:9090`
4. Click **Save & Test** — should say "Successfully queried"

### Import the dashboard
Run this in CMD (one-time):
```bash
curl -X POST "http://admin:admin@localhost:3000/api/dashboards/db" -H "Content-Type: application/json" -d "{\"dashboard\":{\"title\":\"Credit Bureau Platform\",\"uid\":\"credit-bureau-v3\",\"timezone\":\"browser\",\"refresh\":\"30s\",\"schemaVersion\":38,\"time\":{\"from\":\"now-30m\",\"to\":\"now\"},\"templating\":{\"list\":[{\"name\":\"application\",\"label\":\"Application\",\"type\":\"query\",\"datasource\":\"prometheus\",\"query\":\"label_values(jvm_memory_used_bytes, application)\",\"refresh\":2,\"sort\":1},{\"name\":\"instance\",\"label\":\"Instance\",\"type\":\"query\",\"datasource\":\"prometheus\",\"query\":\"label_values(jvm_memory_used_bytes{application=\\\"$application\\\"}, instance)\",\"refresh\":2,\"sort\":1}]},\"panels\":[{\"id\":1,\"title\":\"Uptime\",\"type\":\"stat\",\"gridPos\":{\"x\":0,\"y\":0,\"w\":4,\"h\":4},\"datasource\":\"prometheus\",\"targets\":[{\"expr\":\"process_uptime_seconds{application=\\\"$application\\\",instance=\\\"$instance\\\"}\",\"legendFormat\":\"Uptime\"}],\"options\":{\"reduceOptions\":{\"calcs\":[\"lastNotNull\"]},\"colorMode\":\"value\",\"graphMode\":\"none\"},\"fieldConfig\":{\"defaults\":{\"unit\":\"s\"}}},{\"id\":2,\"title\":\"Heap Used\",\"type\":\"stat\",\"gridPos\":{\"x\":4,\"y\":0,\"w\":4,\"h\":4},\"datasource\":\"prometheus\",\"targets\":[{\"expr\":\"sum(jvm_memory_used_bytes{application=\\\"$application\\\",instance=\\\"$instance\\\",area=\\\"heap\\\"})\",\"legendFormat\":\"Heap\"}],\"options\":{\"reduceOptions\":{\"calcs\":[\"lastNotNull\"]},\"colorMode\":\"value\",\"graphMode\":\"none\"},\"fieldConfig\":{\"defaults\":{\"unit\":\"bytes\"}}},{\"id\":3,\"title\":\"CPU Usage\",\"type\":\"stat\",\"gridPos\":{\"x\":8,\"y\":0,\"w\":4,\"h\":4},\"datasource\":\"prometheus\",\"targets\":[{\"expr\":\"process_cpu_usage{application=\\\"$application\\\",instance=\\\"$instance\\\"}\",\"legendFormat\":\"CPU\"}],\"options\":{\"reduceOptions\":{\"calcs\":[\"lastNotNull\"]},\"colorMode\":\"background\",\"graphMode\":\"none\"},\"fieldConfig\":{\"defaults\":{\"unit\":\"percentunit\"}}},{\"id\":4,\"title\":\"Live Threads\",\"type\":\"stat\",\"gridPos\":{\"x\":12,\"y\":0,\"w\":4,\"h\":4},\"datasource\":\"prometheus\",\"targets\":[{\"expr\":\"jvm_threads_live_threads{application=\\\"$application\\\",instance=\\\"$instance\\\"}\",\"legendFormat\":\"Threads\"}],\"options\":{\"reduceOptions\":{\"calcs\":[\"lastNotNull\"]},\"colorMode\":\"value\",\"graphMode\":\"none\"},\"fieldConfig\":{\"defaults\":{\"unit\":\"short\"}}},{\"id\":5,\"title\":\"JVM Memory\",\"type\":\"timeseries\",\"gridPos\":{\"x\":0,\"y\":4,\"w\":12,\"h\":8},\"datasource\":\"prometheus\",\"targets\":[{\"expr\":\"sum(jvm_memory_used_bytes{application=\\\"$application\\\",instance=\\\"$instance\\\",area=\\\"heap\\\"})\",\"legendFormat\":\"Heap\"},{\"expr\":\"sum(jvm_memory_used_bytes{application=\\\"$application\\\",instance=\\\"$instance\\\",area=\\\"nonheap\\\"})\",\"legendFormat\":\"Non-Heap\"}],\"fieldConfig\":{\"defaults\":{\"unit\":\"bytes\"}}},{\"id\":6,\"title\":\"CPU Over Time\",\"type\":\"timeseries\",\"gridPos\":{\"x\":12,\"y\":4,\"w\":12,\"h\":8},\"datasource\":\"prometheus\",\"targets\":[{\"expr\":\"process_cpu_usage{application=\\\"$application\\\",instance=\\\"$instance\\\"}\",\"legendFormat\":\"Process CPU\"},{\"expr\":\"system_cpu_usage{application=\\\"$application\\\",instance=\\\"$instance\\\"}\",\"legendFormat\":\"System CPU\"}],\"fieldConfig\":{\"defaults\":{\"unit\":\"percentunit\"}}},{\"id\":7,\"title\":\"HTTP Request Rate\",\"type\":\"timeseries\",\"gridPos\":{\"x\":0,\"y\":12,\"w\":12,\"h\":8},\"datasource\":\"prometheus\",\"targets\":[{\"expr\":\"rate(http_server_requests_seconds_count{application=\\\"$application\\\",instance=\\\"$instance\\\"}[1m])\",\"legendFormat\":\"{{method}} {{uri}}\"}],\"fieldConfig\":{\"defaults\":{\"unit\":\"reqps\"}}},{\"id\":8,\"title\":\"JVM Threads\",\"type\":\"timeseries\",\"gridPos\":{\"x\":12,\"y\":12,\"w\":12,\"h\":8},\"datasource\":\"prometheus\",\"targets\":[{\"expr\":\"jvm_threads_live_threads{application=\\\"$application\\\",instance=\\\"$instance\\\"}\",\"legendFormat\":\"Live\"},{\"expr\":\"jvm_threads_daemon_threads{application=\\\"$application\\\",instance=\\\"$instance\\\"}\",\"legendFormat\":\"Daemon\"}],\"fieldConfig\":{\"defaults\":{\"unit\":\"short\"}}}]},\"overwrite\":true,\"folderId\":0}"
```

Then open: http://localhost:3000/d/credit-bureau-v3/credit-bureau-platform
Select Application and Instance from the dropdowns.

---

## What We Changed From Original Code

### 1. Java Version (pom.xml)
- Changed from Java 17 to Java 21 to match installed JDK
- Upgraded Lombok to 1.18.34 (Java 21 compatible)
- Added Lombok annotation processor to commons/pom.xml

### 2. Swagger Config (commons OpenApiConfig.java)
- Already existed in commons — reads `spring.application.name` dynamically
- Each service automatically shows its own name in Swagger UI

### 3. Prometheus Metrics Tag (all 4 service application.yml)
- Added `management.metrics.tags.application: ${spring.application.name}`
- This adds the `application` label to all metrics
- Required for Grafana dashboard dropdowns to work

### 4. prometheus.yml
- Changed from Docker service names to actual machine IP
- Required because Prometheus runs in Docker but services run locally

---

## Files in This Project

| File | Purpose |
|------|---------|
| `pom.xml` | Parent Maven config — Java version, dependencies |
| `init-db.sql` | Creates all database tables — run once |
| `seed-data.sql` | Inserts dummy data — run once after init-db.sql |
| `prometheus.yml` | Prometheus scrape config — update YOUR_LOCAL_IP |
| `grafana-dashboard.json` | Grafana dashboard — import via curl command above |
| `dev-portal.html` | Open in browser — all service links in one place |
| `docker-compose.yml` | Alternative: run everything in Docker |

---

## Troubleshooting

**Services won't start**
- Check Eureka is fully started first (wait for "Started EurekaServerApplication")
- Check PostgreSQL is running

**Password auth failed for creditbureauuser**
- Open pgAdmin → run: `ALTER USER creditbureauuser WITH PASSWORD 'creditbureaupassword';`

**Prometheus targets showing DOWN**
- Make sure your IP in prometheus.yml is correct
- Run `ipconfig` again — IP may have changed if you switched networks
- Recreate container: `docker stop prometheus && docker rm prometheus` then run docker run command again

**Grafana dashboard shows No Data**
- Check Prometheus targets are all UP at http://localhost:9090/targets
- Make sure Application and Instance dropdowns are both selected
- Change time range to "Last 5 minutes"

**Build fails with Lombok errors**
- Make sure IntelliJ Maven Runner JRE is set to Corretto-21
- Run `mvn clean install -DskipTests` from CMD instead

**Port already in use**
- Run: `netstat -ano | findstr :8081` to find the process
- Kill it: `taskkill /PID <pid> /F`
