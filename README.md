# FinTech PCI-DPDPA Governance Prototype

**GovernanceX | Enterprise Decision Center**

A Java 21, Spring Boot, Kafka and PostgreSQL microservices prototype demonstrating payment-event auditability, consent governance, compliance evidence, security controls and operational observability through one integrated application.

> **Prototype and demonstration only.** Uses synthetic data and illustrates PCI DSS-aligned and DPDPA-related architecture patterns; it is not a certification or compliance determination.

## Project at a glance

**Application:** [http://localhost:8184](http://localhost:8184)  
**Technology:** Java 21 · Spring Boot 3.5.3 · Kafka · PostgreSQL · Docker Compose · Prometheus · Grafana  
**Experience:** Persona-driven demonstration login, executive metrics, consent-aware transaction journey, audit intelligence, control evidence and observability.

The demonstration sign-in accepts any non-empty username and password and lets visitors explore as a Payments Operations Lead, Privacy Officer, Internal Auditor, or Security & Compliance Officer. It is a local **UI simulation**, not an authentication mechanism.

## Implementation status and roadmap

| Phase | Scope delivered in the prototype | Status |
|---|---|---|
| **Phase 1** | Java/Spring Boot service foundations, Docker Compose, Kafka, PostgreSQL and gateway placeholder | ✅ Implemented |
| **Phase 2** | Kafka-based payment audit events and PostgreSQL audit persistence | ✅ Implemented |
| **Phase 3** | Consent grant, lookup, revoke and audit event generation | ✅ Implemented |
| **Phase 4** | Governance reporting service, executive KPIs, audit/event APIs, evidence checks and CSV export | ✅ Implemented |
| **Phase 5** | Security headers, optional API-key checks, governed consent-aware transaction endpoint, correlation IDs, hash-chained workflow evidence and basic automated checks | ✅ Prototype implemented |
| **Phase 6** | Actuator health and Prometheus metrics, Prometheus scrape configuration, Grafana with provisioned data source | ✅ Prototype running locally |
| **Phase 7** | Optional Compose hardening overlay for governance-service: no-new-privileges, capability reduction, read-only root, tmpfs and resource limits | ✅ Prototype configured |

The phases above describe **implemented prototype scope**, not full production PCI DSS controls, enterprise identity/RBAC, distributed tracing, Kubernetes or service mesh.

## Architecture

```text
Browser: GovernanceX (http://localhost:8184)
  |  Persona-driven sign-in and executive overview
  |  Guided consent -> synthetic payment -> audit -> evidence journey
  v
Governance Service (8084 inside Docker)
  |-- Metrics, audit events, evidence checks and CSV export
  |-- Consent-aware workflow decision + correlation UUID
  |-- PostgreSQL governance_decision_ledger (UTC timestamps, SHA-256 hash chain)
  |-- Actuator /actuator/health and /actuator/prometheus
  |
  +--> Consent Service --> PostgreSQL consent records
  +--> Payment Service --> Kafka audit-topic --> Audit Service --> PostgreSQL audit_events

Prometheus (localhost:9090) --> Governance Actuator metrics
Grafana (localhost:3000) --> Prometheus data source
```

The gateway service is currently a foundation placeholder. The consent-aware decision applies to the **GovernanceX workflow route**; direct calls to the separate payment-service do not automatically inherit that policy.

## GovernanceX user journeys

### 1. Executive overview

The homepage displays audit-event counts, payment activity, active consents and timestamp completeness. The dashboard links these metrics to an end-to-end governance demonstration.

**Latest user-observed sample:** 11 audit events, 5 payment events, 2 active consents and 3 historical timestamp gaps. These are example database values and change when demo actions are performed.

### 2. Consent-aware synthetic transaction

1. Sign in with any non-empty demo credentials and select a persona.
2. Open **Privacy & consent** and grant consent for a synthetic customer and purpose `PAYMENT_PROCESSING`.
3. Open **Transaction & consent journey** and submit the synthetic request.
4. The governed endpoint checks for an `ACTIVE` consent matching the customer and purpose.
5. If matched, it submits a synthetic payment event; otherwise it returns a denied decision.
6. Review the generated correlation ID, decision ledger and audit-event view.
7. Revoke consent and repeat the governed request to demonstrate denial.

This does **not** process a real card payment. The workflow records a correlation ID and forwards it as an HTTP header, while propagation into existing payment Kafka/audit rows is a separate integration concern.

### 3. Audit intelligence and evidence

- Recent payment and consent audit records, with event identifiers and timestamps.
- Workflow decision ledger linking correlation IDs, consent IDs, customer, purpose and decision.
- SHA-256 hash-chain verification to illustrate **tamper-evidence**.
- Governance control statuses and downloadable CSV evidence.
- Automated prototype checks for ledger hash-chain consistency and workflow timestamp completeness.

The workflow ledger is **tamper-evident, not immutable/WORM storage**. It does not impose a formal retention schedule. Three older `audit_events` rows still have missing timestamps; new workflow decision records use PostgreSQL `TIMESTAMPTZ NOT NULL`.

### 4. Persona-driven business value

| Persona | Demonstration value |
|---|---|
| Payments Operations Lead | Trace synthetic transactions and inspect operational evidence |
| Privacy Officer | Demonstrate purpose-specific consent grant, review and revocation |
| Internal Auditor | Inspect event history, evidence checks and timestamp exceptions |
| Security & Compliance Officer | Review access-control concepts, hash-chain checks, health and monitoring |

## Phase 5: Security and governance controls

- HTTP response security headers and request correlation identifiers.
- Optional API-key enforcement on governance APIs, disabled by default for the demo UI.
- Consent-aware `POST /api/workflow/authorize` that denies requests without matching active consent.
- Decision records in `governance_decision_ledger`, including timestamps and hash chaining.
- `/api/workflow/ledger` for hash-chain verification and `/api/workflow/tests` for basic control checks.
- PCI DSS-aligned **demonstration topics**: access control, logging, data minimization and security monitoring.

The demo login accepts any non-empty credentials and must not be presented as production authentication. No real payment-card data should be entered.

## Phase 6: Observability

| Component | Local URL | Use |
|---|---|---|
| Spring Boot Actuator | `http://localhost:8184/actuator/health` | Governance service health |
| Prometheus | `http://localhost:9090` | Scrape and query service metrics |
| Grafana | `http://localhost:3000` | Operational metric exploration |

In Prometheus, query `up{job="governance-service"}` to inspect the scrape result. Grafana's default configured username is `admin` unless overridden; its password is provided through the local `.env` variable `GRAFANA_ADMIN_PASSWORD`. Do not commit `.env`.

## Phase 7: Container hardening demonstration

The optional `docker-compose.phase567.yml` overlay applies security settings to **governance-service**, including dropped Linux capabilities, `no-new-privileges`, a read-only root filesystem with temporary storage, and resource limits. The same overlay adds Prometheus and Grafana services. This is a Docker Compose demonstration, not a Kubernetes deployment.

## Repository structure

```text
fintech-pci-dpdpa-governance-prototype/
├── audit-service/
├── consent-service/
├── gateway-service/
├── governance-service/
│   ├── src/main/java/com/demo/governance/
│   │   ├── GovernanceApplication.java
│   │   ├── GovernanceController.java
│   │   ├── GovernanceRepository.java
│   │   └── GovernedWorkflowController.java
│   └── src/main/resources/static/index.html
├── payment-service/
├── observability/
│   ├── prometheus.yml
│   └── grafana-datasource.yml
├── scripts/
├── shared/
├── docker-compose.yml
├── docker-compose.phase567.yml
├── install-governance-unified.ps1
├── README.md
└── LICENSE
```

## Build and run (Windows PowerShell)

From the repository root:

```powershell
mvn -f .\governance-service\pom.xml clean package
docker compose -f docker-compose.yml -f docker-compose.phase567.yml config
docker compose -f docker-compose.yml -f docker-compose.phase567.yml up -d --build
docker compose -f docker-compose.yml -f docker-compose.phase567.yml ps
```

If installing the unified interface into an earlier Phase 4 checkout, first run:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\install-governance-unified.ps1
```

To inspect startup logs:

```powershell
docker compose -f docker-compose.yml -f docker-compose.phase567.yml logs --tail 100 governance-service
```

## Selected endpoints

| Service | Endpoint | Purpose |
|---|---|---|
| Governance | `GET /` | Unified GovernanceX UI and demo login |
| Governance | `GET /api/dashboard/overview` | Executive KPIs |
| Governance | `GET /api/events?limit=25` | Recent audit events |
| Governance | `GET /api/evidence` | Control observations |
| Governance | `GET /api/evidence.csv` | CSV evidence export |
| Governance | `POST /api/workflow/authorize` | Consent-aware synthetic transaction decision |
| Governance | `GET /api/workflow/ledger` | Correlation ledger and hash-chain verification |
| Governance | `GET /api/workflow/tests` | Automated prototype checks |
| Governance | `GET /actuator/health` | Service health |
| Governance | `GET /actuator/prometheus` | Prometheus-format metrics |
| Consent | `POST /consents`, `GET /consents/customer/{customerId}`, `DELETE /consents/{consentId}` | Consent lifecycle |
| Payment | `POST /payments` | Synthetic payment event |

## Version

**Implementation milestone:** Phases 1–7 demonstrated at prototype scope.  
**UI:** Unified GovernanceX Enterprise Decision Center at `http://localhost:8184/`.  
**Release tagging:** Use the repository's existing tags as history; select a new version only after validating and committing this consolidated milestone.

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
