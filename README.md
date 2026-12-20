# FinTech PCI-DPDPA Governance Prototype

A cloud-native governance, audit, compliance, and security platform demonstrating event-driven audit logging, payment governance, PCI-DSS foundations, and DPDPA-aligned architecture using Spring Boot, Kafka, PostgreSQL, and Docker.

---

# Overview

This project demonstrates how modern financial services platforms can implement:

- Governance by Design
- Security by Design
- Compliance by Design56
- Event-Driven Architecture
- Auditability and Traceability
- Cloud-Native Deployment
- Regulatory Controls Foundations

The platform is being developed iteratively to serve as a reference architecture for:

- PCI DSS
- DPDPA
- Payment Audit Requirements
- Security Architecture
- Governance and Risk Management
- Enterprise Microservices Platforms

---

# Architecture

```text
                    +-------------------+
                    | Gateway Service   |
                    +---------+---------+
                              |
                              |
                    +---------v---------+
                    | Payment Service   |
                    +---------+---------+
                              |
                              |
                              v

                       Kafka Topic
                       audit-topic

                              |
                              |
                              v

                    +---------+---------+
                    | Audit Service     |
                    +---------+---------+
                              |
                              |
                              v

                    +-------------------+
                    | PostgreSQL        |
                    | Audit Repository  |
                    +-------------------+
```

---

# Current Status

## ✅ Phase 1 - Infrastructure Foundation

Completed:

- Java 21
- Spring Boot 3.5
- Docker Desktop
- Docker Compose
- Payment Service
- Audit Service
- Gateway Service
- PostgreSQL
- Kafka
- Zookeeper
- Maven Build Pipeline

---

## ✅ Phase 2 - Event Driven Audit Framework

Completed:

- Kafka Producer
- Kafka Consumer
- Audit Event Model
- Audit Topic
- JSON Event Processing
- Spring Data JPA
- PostgreSQL Persistence
- Event Streaming
- Audit APIs

Verified End-to-End:

```text
Payment Service
        |
        ▼
Kafka Producer
        |
        ▼
audit-topic
        |
        ▼
Audit Consumer
        |
        ▼
PostgreSQL
        |
        ▼
Audit Count API
```

---

## 🚧 Phase 3 - DPDPA Governance Layer

In Progress:

- Consent Service
- Consent APIs
- Consent Repository
- Consent Event Publishing
- Consent Revocation APIs
- Governance Metrics

---

# Technology Stack

| Layer | Technology |
|---------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.5 |
| Messaging | Apache Kafka |
| Database | PostgreSQL 16 |
| Container Platform | Docker |
| Orchestration | Docker Compose |
| Persistence | Spring Data JPA |
| Build Tool | Maven |
| Source Control | GitHub |

---

# Repository Structure

```text
fintech-pci-dpdpa-governance-prototype

├── audit-service
│   ├── Dockerfile
│   ├── pom.xml
│   └── src

├── payment-service
│   ├── Dockerfile
│   ├── pom.xml
│   └── src

├── gateway-service
│   ├── Dockerfile
│   ├── pom.xml
│   └── src

├── shared

├── docker-compose.yml

├── README.md

└── LICENSE
```

---

# Running the Platform

## Build Services

### Payment Service

```bash
cd payment-service

mvn clean package
```

### Audit Service

```bash
cd audit-service

mvn clean package
```

### Gateway Service

```bash
cd gateway-service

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

Expected:

```text
postgres

kafka

zookeeper

payment-service

audit-service

gateway-service
```

---

# API Endpoints

## Gateway Service

```http
GET /
```

Response:

```text
Gateway Service Running
```

---

## Payment Service

Create Payment

```http
POST /payments
```

PowerShell:

```powershell
Invoke-RestMethod `
-Method POST `
-Uri "http://localhost:8181/payments"
```

Sample Response

```json
{
  "eventId":"e6b63ec5-0731-4fde-93c1-53029a407b9f",
  "service":"payment-service",
  "actor":"customer1",
  "eventType":"PAYMENT_CREATED",
  "payload":"TOKEN123",
  "timestamp":"2026-12-06T23:55:03Z"
}
```

---

## Audit Service

Health Check

```http
GET /health
```

PowerShell:

```powershell
Invoke-RestMethod `
-Uri "http://localhost:8182/health"
```

---

Audit Count

```http
GET /audit/count
```

PowerShell:

```powershell
Invoke-RestMethod `
-Uri "http://localhost:8182/audit/count"
```

Response:

```text
1
```

(or higher depending upon events processed)

---

# Phase 2 Achievement

The following workflow has been implemented and validated:

```text
Create Payment

      │

      ▼

Publish Event

      │

      ▼

Kafka Topic

      │

      ▼

Audit Consumer

      │

      ▼

Persist Event

      │

      ▼

PostgreSQL

      │

      ▼

Governance Reporting APIs
```

Audit records are automatically persisted whenever payment events are published.

---

# Security Objectives

This platform demonstrates:

- Centralized Audit Logging
- Event Traceability
- Security Architecture Patterns
- Auditability
- Governance Controls
- Compliance Foundations
- Event Driven Monitoring
- Payment System Observability

---

# Roadmap

## ✅ Phase 1

Infrastructure Foundation

---

## ✅ Phase 2

Event Driven Audit Framework

---

## 🚧 Phase 3

DPDPA Governance Layer

- Consent Service
- Consent Repository
- Consent APIs
- Consent Revocation
- Consent Audit Trail

---

## Phase 4

Governance Dashboard

- Reporting APIs
- Compliance Metrics
- Audit Summary APIs
- Governance Reports

---

## Phase 5

PCI DSS Controls

- Card Tokenization
- Encryption Services
- Secrets Management
- Data Classification
- RBAC

---

## Phase 6

Observability

- OpenTelemetry
- Prometheus
- Grafana
- ELK Stack
- Audit Monitoring

---

## Phase 7

Cloud Native Security

- Kubernetes
- Service Mesh
- Zero Trust Architecture
- Policy Enforcement
- Runtime Security

---

# Version

```text
Current Version : v0.2.0

Status          : Phase 2 Completed

Next Milestone  : Phase 3 - DPDPA Consent Framework
```

---

# Author

## Pankaj Bijwe

FinTech PCI-DPDPA Governance Prototype was designed and developed as a cloud-native governance, compliance, and audit architecture accelerator to demonstrate how modern payment platforms can implement security-by-design, compliance-by-design, and governance-by-design principles using microservices, event-driven architecture, API-first development, and containerized deployment models.

The platform serves as a reference implementation for:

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

# Disclaimer

This project is intended solely for demonstration, learning, architecture exploration, research, and professional portfolio purposes.

The implementation showcases architectural patterns, governance controls, security concepts, compliance workflows, and microservices-based design approaches commonly used within modern financial services platforms.
