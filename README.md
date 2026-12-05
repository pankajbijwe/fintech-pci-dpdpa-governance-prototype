# FinTech PCI-DPDPA Governance Prototype

A cloud-native microservices governance platform demonstrating audit logging, compliance controls, payment system governance, and enterprise architecture patterns aligned with PCI DSS, DPDPA, and modern fintech security requirements.

---

## Overview

This project is a proof-of-concept implementation of a governance and audit framework for cloud-native fintech applications.

The platform demonstrates:

- Microservices architecture
- Centralized audit logging
- Event-driven architecture using Kafka
- API Gateway pattern
- Payment service orchestration
- Governance and compliance controls
- Docker-based deployment
- PostgreSQL persistence layer
- Enterprise observability foundations

---

## Architecture

```text
                    +----------------+
                    | Gateway Service|
                    +-------+--------+
                            |
                            |
          +----------------+----------------+
          |                                 |
          |                                 |
+---------v---------+             +---------v---------+
| Payment Service   |             | Future Services   |
+---------+---------+             +-------------------+
          |
          |
          v

+-------------------+
| Kafka             |
| Event Streaming   |
+---------+---------+
          |
          |
          v

+-------------------+
| Audit Service     |
+---------+---------+
          |
          |
          v

+-------------------+
| PostgreSQL        |
+-------------------+
```

---

## Current Implementation Status

### Phase 1

Completed:

- Docker Compose environment
- Spring Boot 3.5.3 services
- Java 21 support
- Payment Service
- Audit Service
- Gateway Service
- PostgreSQL container
- Kafka container
- Zookeeper container
- Docker image build pipeline

---

## Technology Stack

| Component | Technology |
|------------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.5 |
| Messaging | Apache Kafka |
| Database | PostgreSQL 16 |
| Containerization | Docker |
| Orchestration | Docker Compose |
| Build Tool | Maven |
| Source Control | GitHub |

---

## Project Structure

```text
fintech-pci-dpdpa-governance-prototype

├── audit-service
│   ├── Dockerfile
│   ├── pom.xml
│   └── src

├── gateway-service
│   ├── Dockerfile
│   ├── pom.xml
│   └── src

├── payment-service
│   ├── Dockerfile
│   ├── pom.xml
│   └── src

├── shared

└── docker-compose.yml
```

---

## Build Instructions

Build services:

```bash
cd payment-service
mvn clean package

cd ../audit-service
mvn clean package

cd ../gateway-service
mvn clean package
```

---

## Build Docker Images

```bash
docker compose build
```

---

## Start Platform

```bash
docker compose up -d
```

---

## Verify Containers

```bash
docker ps
```

Expected services:

```text
payment-service
audit-service
gateway-service
postgres
kafka
zookeeper
```

---

## API Endpoints

### Gateway

```http
GET /
```

Example:

```bash
curl http://localhost:8180
```

---

### Audit Service

```http
GET /health
```

Example:

```bash
curl http://localhost:8182/health
```

---

### Payment Service

```http
POST /payments
```

Example:

```bash
curl -X POST http://localhost:8181/payments
```

---

## Future Roadmap

### Phase 2

- Kafka Producer Implementation
- Kafka Consumer Implementation
- Audit Event Model
- PostgreSQL Persistence
- JSON Structured Logging
- Correlation IDs

### Phase 3

- PCI DSS Controls
- Card Tokenization
- Encryption Services
- Secrets Management
- RBAC

### Phase 4

- DPDPA Consent Management
- Consent APIs
- Data Subject Requests
- Data Retention Controls
- Privacy Governance

### Phase 5

- OpenTelemetry
- Prometheus
- Grafana
- ELK Stack
- Governance Dashboards

### Phase 6

- Kubernetes Deployment
- Service Mesh
- Zero Trust Architecture
- Security Policies
- Compliance Reporting

---

## Security Objectives

This project aims to demonstrate:

- Secure software architecture
- Auditability
- Compliance by design
- Governance automation
- Event-driven monitoring
- Payment system observability

---

## Author

### Pankaj Bijwe

FinTech PCI-DPDPA Governance Prototype was designed and developed as a cloud-native governance, compliance, and audit architecture accelerator to demonstrate how modern payment platforms can implement security-by-design, compliance-by-design, and governance-by-design principles using microservices, event-driven architecture, API-first development, and containerized deployment models.

The platform serves as a reference implementation for key enterprise capabilities including:

- PCI DSS aligned controls
- DPDPA governance patterns
- Audit logging and traceability
- Event-driven monitoring
- Microservices architecture
- Payment system governance
- Cloud-native deployment
- Security architecture best practices
- Compliance automation foundations

### Connect

GitHub  
https://github.com/pankajbijwe

LinkedIn  
https://www.linkedin.com/in/pankajbijwe/

---

## Disclaimer

This project is intended solely for demonstration, learning, architecture exploration, research, and professional portfolio purposes.
