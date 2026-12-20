# FinTech PCI-DPDPA Governance Prototype

A cloud-native fintech architecture prototype demonstrating payment audit events, consent lifecycle management, governance metrics, and event-driven persistence using Java 21, Spring Boot, Apache Kafka, PostgreSQL, and Docker Compose.

> **Scope:** Educational reference implementation. PCI DSS and DPDPA concepts are demonstrated, not certified or fully implemented.

---

## Overview

The project explores security by design, governance by design, and event-driven auditability for a multi-service payment platform.

The current implementation includes:

- **Payment Service:** Generates demonstration payment audit events.
- **Audit Service:** Consumes events from Kafka and persists them in PostgreSQL.
- **Consent Service:** Creates, retrieves and revokes purpose-specific consent records; publishes grant/revoke audit events.
- **Gateway Service:** Running foundation service; full API routing and access control are not yet implemented.
- **Governance metrics:** Basic consent totals, active and revoked counts.

## Architecture

```text
Payment Service (8181) ---- PAYMENT_CREATED -------+
                                                   |
Consent Service (8183) --- CONSENT_GRANTED --------+--> Kafka audit-topic
                       \-- CONSENT_REVOKED --------+          |
                                                              v
                                                        Audit Service (8182)
                                                              |
                                                              v
                                                         PostgreSQL

Consent Service (8183) ---------> PostgreSQL consents table

Gateway Service (8180): foundation/placeholder, not a complete proxy
```

## Current Implementation Status

### ✅ Phase 1: Infrastructure Foundation

- Java 21 and Spring Boot 3.5.3 microservices
- Docker Compose with Apache Kafka, ZooKeeper and PostgreSQL 16
- Payment, Audit and Gateway foundations
- Maven and container image builds

### ✅ Phase 2: Event-Driven Audit Framework

- JSON audit event publishing to Kafka `audit-topic`
- Audit consumer using group `audit-group`
- Spring Data JPA storage in `audit_events`
- `GET /audit/count` API
- Verified `PAYMENT_CREATED` event persisted to PostgreSQL

**Known limitation:** The observed audit rows had `NULL` timestamps. Timestamp mapping must be corrected and verified as part of audit hardening. Historical NULL values require separate backfill if needed.

### ✅ Phase 3: Consent Governance Demonstration

Implemented and verified locally:

- Consent creation with `ACTIVE` status
- Consent retrieval by customer identifier
- Consent withdrawal (status changes to `REVOKED`)
- PostgreSQL persistence in `consents`
- Kafka publication of `CONSENT_GRANTED` and `CONSENT_REVOKED`
- Centralized audit persistence of the two consent event types
- Governance metrics exposed via REST API

**Observed verification:** The test customer `C001`, purpose `PAYMENT_PROCESSING`, had one consent that changed from active to revoked. Metrics changed from `total=1, active=1, revoked=0` to `total=1, active=0, revoked=1`. PostgreSQL subsequently showed `PAYMENT_CREATED`, `CONSENT_GRANTED`, and `CONSENT_REVOKED` events.

This is a **DPDPA-aligned demonstration**, not a legal compliance determination.

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Application framework | Spring Boot 3.5.3 |
| Persistence | Spring Data JPA / Hibernate |
| Event streaming | Apache Kafka |
| Database | PostgreSQL 16 |
| Container platform | Docker Desktop / Docker Compose |
| Build | Maven |
| Source control | Git / GitHub |

## Repository Structure

```text
fintech-pci-dpdpa-governance-prototype/
├── payment-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
├── audit-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
├── consent-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
├── gateway-service/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
├── shared/
├── docker-compose.yml
├── README.md
└── LICENSE
```

## Run Locally (Windows PowerShell)

From the repository root containing `docker-compose.yml`:

```powershell
# Existing services have local Maven builds
mvn -f .\payment-service\pom.xml clean package
mvn -f .\audit-service\pom.xml clean package
mvn -f .\gateway-service\pom.xml clean package

# The Consent Service Dockerfile builds its JAR in a Maven stage
docker compose build
docker compose up -d
docker compose ps
```

Check service logs:

```powershell
docker compose logs --tail 80 consent-service
docker compose logs --tail 80 audit-service
```

### Service URLs

| Service | Host address | Example |
|---|---|---|
| Gateway | `localhost:8180` | `GET /` |
| Payment | `localhost:8181` | `POST /payments` |
| Audit | `localhost:8182` | `GET /health`, `GET /audit/count` |
| Consent | `localhost:8183` | `GET /health`, `POST /consents` |
| PostgreSQL | `localhost:5434` | Container port 5432 |

The addresses and credentials are intended for local testing only.

## REST API Examples

### Payment Service

```powershell
$paymentBase = 'http://' + 'localhost:8181'
Invoke-RestMethod -Method POST -Uri "$paymentBase/payments"
```

This request generates a demonstration `PAYMENT_CREATED` event. It is **not** a real card authorization or settlement flow.

### Audit Service

```powershell
$auditBase = 'http://' + 'localhost:8182'
Invoke-RestMethod -Uri "$auditBase/health"
Invoke-RestMethod -Uri "$auditBase/audit/count"
```

### Consent Service: Grant

```powershell
$consentBase = 'http://' + 'localhost:8183'
$body = @{ customerId = 'C001'; purpose = 'PAYMENT_PROCESSING' } | ConvertTo-Json
$consent = Invoke-RestMethod -Method POST -Uri "$consentBase/consents" -ContentType 'application/json' -Body $body
$consent
```

The response includes `consentId`, `customerId`, `purpose`, `status`, `grantedAt` and `revokedAt`.

Supported demo purpose labels: `PAYMENT_PROCESSING`, `FRAUD_MONITORING`, `MARKETING`.

### Consent Service: Retrieve

```powershell
Invoke-RestMethod -Uri "$consentBase/consents/customer/C001"
```

### Consent Service: Revoke

```powershell
$id = $consent.consentId
Invoke-RestMethod -Method DELETE -Uri "$consentBase/consents/$id"
```

### Governance Metrics

```powershell
Invoke-RestMethod -Uri "$consentBase/governance/metrics"
```

Example after one grant and one revocation:

```json
{
  "totalConsents": 1,
  "activeConsents": 0,
  "revokedConsents": 1
}
```

These metrics are scoped to the consent table, not an enterprise-wide compliance score.

## Verify Audit Records

```powershell
docker compose exec postgres psql -U audit -d auditdb -c "SELECT event_id, service, event_type, timestamp FROM audit_events ORDER BY timestamp DESC NULLS LAST LIMIT 10;"
```

Expected event types after exercising payment and consent flows:

```text
PAYMENT_CREATED
CONSENT_GRANTED
CONSENT_REVOKED
```

Confirm timestamps are populated for newly created audit entries after applying the audit timestamp mapping correction.

## Security Objectives and Limitations

Implemented demonstration concepts:

- Centralized payment and consent event trail
- Purpose-labelled customer consent records
- Consent withdrawal tracking
- Audit reporting foundations
- Event-driven persistence

**Not production-ready:** No authenticated customer identity or authorization is enforced on the demonstration consent APIs. Local database credentials and plaintext Kafka connections are used. The current consent database write and Kafka publish are not atomic; a transactional outbox is required for reliable delivery. Hardening must also address notice and rights workflows, retention and erasure policies, encryption, monitoring, migrations and independent compliance assessment. Use **synthetic identifiers only**.

## Roadmap

- **✅ Phase 1:** Infrastructure Foundation
- **✅ Phase 2:** Event-Driven Audit Framework
- **✅ Phase 3:** Consent Governance Demonstration
- **Phase 4:** Expanded governance dashboards, reporting, audit evidence and timestamp remediation
- **Phase 5:** PCI DSS control demonstrations (tokenization, encryption, secrets, RBAC)
- **Phase 6:** Observability (OpenTelemetry, Prometheus, Grafana, centralized logging)
- **Phase 7:** Cloud-native security (Kubernetes, service mesh, Zero Trust patterns)

## Version

- **Implementation milestone:** Phase 3 demonstrated locally
- **Suggested release tag:** `v0.3.0` (only after commit and tag are created)
- **Next milestone:** Phase 4 governance dashboards and audit hardening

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
