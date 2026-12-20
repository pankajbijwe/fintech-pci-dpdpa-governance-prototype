# FinTech PCI-DPDPA Governance Prototype

A cloud-native microservices governance and audit architecture accelerator demonstrating payment event tracking, consent lifecycle management, compliance evidence reporting, and a local enterprise governance dashboard.

> **Demonstration only:** This project illustrates security and privacy architecture patterns. It does not establish PCI DSS certification or compliance with India's DPDPA.

## Overview

This repository implements a multi-service FinTech prototype across four demonstrated project phases:

1. **Infrastructure:** Docker Compose, Java 21 and Spring Boot service foundations.
2. **Event-driven audit:** Payment events flow through Kafka into PostgreSQL.
3. **Consent governance:** Consent grant/revoke workflows emit independently audit-able events.
4. **Governance command center:** A responsive dashboard and REST reporting service surface metrics, event history, and control evidence checks.

## Architecture

```text
                        Gateway Service (8180)
                        [foundation placeholder]

Payment Service (8181) ----------------------------+
       | PAYMENT_CREATED                           |
       v                                           |
  Kafka audit-topic <--- CONSENT_GRANTED/REVOKED --+--- Consent Service (8183)
       |                                                  |
       v                                                  v
Audit Service (8182)                              PostgreSQL consents
       |
       v
PostgreSQL audit_events
       |
       +------------ Governance Service (8184) -----------+
                       |            |
                  REST evidence   Enterprise dashboard
```

All services use Docker Compose networking. The Gateway currently serves as an architectural placeholder, not a complete secured reverse proxy.

## Implementation Status

### ✅ Phase 1: Infrastructure Foundation

- Spring Boot 3.5.3 with Java 21.
- Docker Desktop and Docker Compose.
- Payment, Audit and Gateway service foundations.
- Kafka, ZooKeeper and PostgreSQL 16.
- Maven build and Docker image workflows.

### ✅ Phase 2: Event-Driven Audit Framework

- Payment service publishes JSON events into `audit-topic`.
- Audit consumer (`audit-group`) persists events via Spring Data JPA.
- PostgreSQL `audit_events` table stores recorded event metadata.
- Audit health and count endpoints.
- Verified `PAYMENT_CREATED` record stored end-to-end.

### ✅ Phase 3: Consent Governance Demonstration

- Consent creation, retrieval and revocation with PostgreSQL persistence.
- Consent status transitions: `ACTIVE` to `REVOKED`.
- Audits for `CONSENT_GRANTED` and `CONSENT_REVOKED`.
- Consent-level governance metrics.
- Verified grant, revoke and event persistence with synthetic customer `C001`.

### ✅ Phase 4: Governance Dashboard and Compliance Evidence

Phase 4 has been deployed and functionally verified on the local desktop environment.

**Governance Service**

- Standalone Spring Boot reporting microservice on host port `8184`.
- JDBC queries over existing `audit_events` and `consents` tables.
- Executive KPI summary for audit activity, payments, active consents and timestamp gaps.
- Event-type distribution and consent lifecycle visualization.
- Evidence checks with `OBSERVED` and `GAP_OR_NOT_TESTED` statuses.
- Recent audit event list without exposing actor or payload in the displayed table.
- CSV evidence report download.
- Responsive enterprise dashboard, manual refresh, and partial API error handling.

**Verified local dashboard state** (illustrative snapshot of the user's test database):

| Metric | Observed value |
|---|---:|
| Total audit events | 3 |
| Payment creation events | 1 |
| Consent granted events | 1 |
| Consent revoked events | 1 |
| Total consent records | 1 |
| Active consents | 0 |
| Revoked consents | 1 |
| Audit events missing timestamps | 3 |

The dashboard reported **Connected** and displayed KPI cards and charts after changing its data request to the dedicated overview API route, `/api/dashboard/overview`.

**Open gap:** All three observed audit rows had missing timestamps. The dashboard detects them; it does not repair historical records. New-event timestamp mapping and historical remediation require verification.

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Application framework | Spring Boot 3.5.3 |
| Persistence | Spring Data JPA / Hibernate, Spring JDBC |
| Messaging | Apache Kafka (`audit-topic`) |
| Database | PostgreSQL 16 |
| Containerization | Docker Desktop, Docker Compose |
| Frontend | HTML, CSS, vanilla JavaScript |
| Build | Apache Maven |
| Version control | Git / GitHub |

## Repository Layout

```text
fintech-pci-dpdpa-governance-prototype/
├── audit-service/
├── payment-service/
├── consent-service/
├── gateway-service/
├── governance-service/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/demo/governance/
│       │   ├── GovernanceApplication.java
│       │   ├── GovernanceController.java
│       │   └── GovernanceRepository.java
│       └── resources/
│           ├── application.yml
│           └── static/index.html
├── shared/
├── scripts/
├── docker-compose.yml
├── README.md
└── LICENSE
```

## Prerequisites

- Java 21 and Maven
- Docker Desktop with Docker Compose
- PowerShell
- Git

Use only test data. The local configuration includes demonstration credentials and is not suitable for internet exposure.

## Build and Run (Windows PowerShell)

From the repository root containing `docker-compose.yml`:

```powershell
mvn -f .\payment-service\pom.xml clean package
mvn -f .\audit-service\pom.xml clean package
mvn -f .\gateway-service\pom.xml clean package

# Consent and Governance use Maven-based Docker build stages.
docker compose config
docker compose build
docker compose up -d
docker compose ps
```

Useful logs:

```powershell
docker compose logs --tail 80 payment-service
docker compose logs --tail 80 audit-service
docker compose logs --tail 80 consent-service
docker compose logs --tail 80 governance-service
```

## Local Endpoints

| Service | Host port | Selected endpoints |
|---|---:|---|
| Gateway | 8180 | `GET /` |
| Payment | 8181 | `POST /payments` |
| Audit | 8182 | `GET /health`, `GET /audit/count` |
| Consent | 8183 | `GET /health`, `POST /consents`, `GET /consents/customer/{customerId}`, `DELETE /consents/{consentId}` |
| Governance | 8184 | `GET /`, `/api/health`, `/api/dashboard/overview`, `/api/metrics`, `/api/evidence`, `/api/events`, `/api/evidence.csv` |
| PostgreSQL | 5434 | Host-mapped to container port 5432 |

## API Walkthrough

To avoid accidental hyperlink markup when copying commands, build the base URLs in PowerShell:

```powershell
$paymentBase = 'http://' + 'localhost:8181'
$auditBase = 'http://' + 'localhost:8182'
$consentBase = 'http://' + 'localhost:8183'
$governanceBase = 'http://' + 'localhost:8184'
```

### Payment audit

```powershell
Invoke-RestMethod -Method POST -Uri "$paymentBase/payments"
Invoke-RestMethod -Uri "$auditBase/audit/count"
```

The payment endpoint creates a simulated audit event. It is not a real card authorization, capture or settlement workflow.

### Grant consent

```powershell
$body = @{ customerId = 'C001'; purpose = 'PAYMENT_PROCESSING' } | ConvertTo-Json
$consent = Invoke-RestMethod -Method POST -Uri "$consentBase/consents" -ContentType 'application/json' -Body $body
$consent
```

### Retrieve consent

```powershell
Invoke-RestMethod -Uri "$consentBase/consents/customer/C001"
```

### Revoke consent

```powershell
$id = $consent.consentId
Invoke-RestMethod -Method DELETE -Uri "$consentBase/consents/$id"
```

### Governance APIs

```powershell
Invoke-RestMethod -Uri "$governanceBase/api/health"
Invoke-RestMethod -Uri "$governanceBase/api/dashboard/overview"
Invoke-RestMethod -Uri "$governanceBase/api/evidence"
Invoke-RestMethod -Uri "$governanceBase/api/events?limit=10"
Invoke-WebRequest -Uri "$governanceBase/api/evidence.csv" -OutFile '.\governance-evidence.csv'
```

### Governance dashboard

Open the local dashboard at **`http://localhost:8184`**. The dashboard includes KPI cards, an event distribution chart, a consent lifecycle chart, control evidence statuses, recent audit events, an evidence CSV download and manual refresh.

## Evidence Checks

| Control identifier | Meaning |
|---|---|
| `AUDIT_STORAGE` | At least one stored audit event observed |
| `PAYMENT_TRACE` | `PAYMENT_CREATED` event observed |
| `CONSENT_GRANT_TRACE` | `CONSENT_GRANTED` event observed |
| `CONSENT_REVOKE_TRACE` | `CONSENT_REVOKED` event observed |
| `AUDIT_TIMESTAMPS` | All stored audit events must have timestamps |

These evidence checks demonstrate observed records, not a formal compliance assessment or complete control test.

### Verify data in PostgreSQL

```powershell
docker compose exec postgres psql -U audit -d auditdb -c "SELECT event_id, service, event_type, timestamp FROM audit_events ORDER BY timestamp DESC NULLS LAST LIMIT 10;"
```

## Security and Data Quality Limitations

- The audit timestamp completeness check currently reports a gap on historical sample records.
- The demo does not authenticate or authorize end users on the governance and consent APIs.
- The existing Kafka and database configuration requires production security hardening.
- Consent persistence and Kafka publication are not atomic; use a transactional outbox for reliable delivery in a production design.
- Compliance programs need policy ownership, retention controls, access reviews, tests, legal interpretation and independent assurance.
- Use synthetic customer and payment test data only.

## Roadmap

- ✅ **Phase 1:** Infrastructure Foundation
- ✅ **Phase 2:** Event-Driven Audit Framework
- ✅ **Phase 3:** Consent Governance Demonstration
- ✅ **Phase 4:** Governance Command Center, Reporting APIs, Evidence Export
- ⬜ **Phase 5:** PCI DSS control demonstrations, tokenization, encryption, secrets and RBAC
- ⬜ **Phase 6:** Observability, tracing, metrics, centralized logging and alerting
- ⬜ **Phase 7:** Kubernetes, service mesh, Zero Trust and policy enforcement

## Version

- **Implementation state:** Phase 4 verified locally
- **Suggested tag:** `v0.4.0` after Git commit and release tagging
- **Next priority:** Remediate audit timestamp gaps and strengthen access controls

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
