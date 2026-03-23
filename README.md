# Enterprise Inventory Management SaaS

A production-ready inventory management system built with **Hexagonal Domain-Driven Design** architecture, featuring Angular 21 frontend with Signals, Open Liberty backend with MicroProfile, Apache Kafka event messaging, and Kubernetes deployment.

## Architecture Overview

```
                    ┌─────────────────────────────────────────────────────────┐
                    │                   GCP Cloud (GKE)                       │
                    │                                                         │
                    │  ┌──────────┐    ┌──────────────┐    ┌──────────────┐  │
                    │  │  Angular  │───>│ Open Liberty  │───>│  PostgreSQL  │  │
                    │  │  21       │    │  (REST API)   │    │  16          │  │
                    │  │  (Nginx)  │    │  MicroProfile │    │  Database    │  │
                    │  └──────────┘    └──────┬───────┘    └──────────────┘  │
                    │                         │                               │
                    │                    ┌────▼─────┐                         │
                    │                    │  Apache   │                         │
                    │                    │  Kafka    │                         │
                    │                    └──────────┘                         │
                    └─────────────────────────────────────────────────────────┘
```

### Hexagonal (Ports & Adapters) Architecture

```
┌───────────────────────────────────────────────────────────────────┐
│                    Infrastructure Layer                            │
│  ┌─────────────┐  ┌───────────────────────────────────────────┐  │
│  │  REST API    │  │              Adapters (Out)               │  │
│  │  (Adapter In)│  │  ┌──────────┐ ┌────────┐ ┌──────────┐   │  │
│  │  JAX-RS     │  │  │ JPA Repos │ │ Kafka  │ │ Security │   │  │
│  └──────┬──────┘  │  └─────┬────┘ └───┬────┘ └────┬─────┘   │  │
│  ┌──────▼─────────┴────────▼──────────▼────────────▼──────┐  │  │
│  │                   Application Layer                      │  │  │
│  │    Use Cases │ DTOs │ Mappers │ Event Publishing          │  │  │
│  │  ┌──────────────────────────────────────────────────┐   │  │  │
│  │  │                 Domain Layer                       │   │  │  │
│  │  │   Entities │ Domain Services │ Ports │ Events      │   │  │  │
│  │  └──────────────────────────────────────────────────┘   │  │  │
│  └──────────────────────────────────────────────────────────┘  │  │
└───────────────────────────────────────────────────────────────────┘
```

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | Angular 21, TypeScript, Angular Material, Signals, Chart.js |
| Backend | Java 17, Jakarta EE 10, MicroProfile 6.1, Open Liberty |
| Database | PostgreSQL 16 (prod), H2 (dev) |
| Messaging | Apache Kafka (MicroProfile Reactive Messaging) |
| Security | JWT (MicroProfile JWT), PBKDF2 password hashing |
| API Docs | OpenAPI (MicroProfile OpenAPI) |
| Testing | JUnit 5, Mockito, Cucumber BDD, RestAssured, Playwright |
| Containers | Docker (multi-stage builds), Docker Compose |
| Orchestration | Kubernetes, Helm 3 |
| Cloud | Google Cloud Platform (GKE) |

## Features

### Backend
- **CRUD Operations** - Products, Categories, Suppliers with full REST API
- **Hexagonal/DDD Architecture** - Clean separation with Ports & Adapters
- **JPA Persistence** - Entity relationships, pagination, batch operations
- **JWT Security** - Role-based access (ADMIN, USER, VIEWER)
- **Kafka Events** - ProductCreated, ProductUpdated, StockAlert events
- **OpenAPI Documentation** - Auto-generated from annotations
- **Batch Import** - Import products from CSV/JSON
- **Export** - CSV and PDF export endpoints
- **Health & Metrics** - MicroProfile Health and Metrics endpoints

### Frontend
- **Angular 21 Signals** - Modern reactive state management
- **Angular Material** - Full Material Design UI with custom theme
- **Data Tables** - Server-side pagination, sorting, filtering
- **Charts** - Bar, pie, and line charts with Chart.js
- **Dashboard** - KPI cards, real-time metrics
- **Export** - Client-side PDF (jsPDF) and CSV generation
- **Batch Import** - CSV file upload with preview
- **JWT Auth** - Login, register, route guards, role-based UI

### Testing
- **Unit Tests** - JUnit 5 + Mockito (domain services, use cases)
- **Integration Tests** - RestAssured (REST endpoints)
- **BDD Tests** - Cucumber with Gherkin feature files
- **E2E Tests** - Playwright (login, CRUD, navigation, dashboard)
- **Frontend Unit Tests** - Jasmine/Karma (services, components)

### DevOps
- **Docker** - Multi-stage builds, Docker Compose with Kafka + Zookeeper + Kafka UI
- **Kubernetes** - Raw manifests + Helm chart with HPA
- **GCP Deployment** - Automated GKE deployment script

## Prerequisites

- **Java 17** (Eclipse Temurin or OpenJ9)
- **Maven 3.9+**
- **Node.js 22+** and **npm 10+**
- **Docker** and **Docker Compose**
- **kubectl** and **Helm 3** (for K8s deployment)
- **Google Cloud SDK** (for GCP deployment)

## Quick Start

### Docker Compose (recommended)

```bash
# Start all services (Postgres, Kafka, Zookeeper, Backend, Frontend, Kafka UI)
docker-compose up --build

# Access points:
# Frontend:    http://localhost
# Backend API: http://localhost:9080/api
# OpenAPI UI:  http://localhost:9080/openapi/ui
# Kafka UI:    http://localhost:8080
# Health:      http://localhost:9080/health
```

### Development Setup

```bash
# Backend (terminal 1)
cd backend
mvn liberty:dev

# Frontend (terminal 2)
cd frontend
npm install
ng serve

# Access: http://localhost:4200 (proxied to backend at :9080)
```

## Running Tests

```bash
# Backend unit tests
cd backend && mvn test

# Backend integration tests
cd backend && mvn verify

# Frontend unit tests
cd frontend && ng test --watch=false

# Playwright E2E tests
cd frontend && npx playwright test

# All tests
cd backend && mvn verify && cd ../frontend && ng test --watch=false && npx playwright test
```

## Kubernetes Deployment

### Helm (recommended)

```bash
helm install enterprise-saas k8s/helm/enterprise-saas \
  --namespace enterprise --create-namespace \
  --set backend.image.tag=v1.0.0

# Upgrade
helm upgrade enterprise-saas k8s/helm/enterprise-saas -n enterprise
```

### GCP (GKE)

```bash
export GCP_PROJECT_ID=your-project-id
chmod +x deploy/gcp-deploy.sh
./deploy/gcp-deploy.sh
```

## Project Structure

```
enterprise-saas/
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       ├── main/java/com/enterprise/inventory/
│       │   ├── domain/           # Entities, Ports, Services, Events
│       │   ├── application/      # Use Cases, DTOs, Mappers
│       │   └── infrastructure/   # REST, JPA, Kafka, Security
│       ├── main/liberty/config/  # server.xml
│       └── test/                 # Unit, Integration, BDD tests
├── frontend/
│   ├── package.json
│   ├── Dockerfile, nginx.conf
│   ├── playwright.config.ts
│   ├── src/app/
│   │   ├── core/                 # Services, Guards, Interceptors, Models
│   │   ├── layout/               # Header, Sidebar, Main Layout
│   │   └── features/             # Auth, Dashboard, Products, Categories,
│   │                               Suppliers, Reports
│   └── e2e/                      # Playwright E2E tests
├── k8s/
│   ├── helm/enterprise-saas/     # Helm chart
│   └── *.yaml                    # Raw K8s manifests
├── deploy/
│   ├── gcp-deploy.sh
│   └── skaffold.yaml
└── docker-compose.yml
```

## Environment Variables

| Variable | Description | Default |
|----------|------------|---------|
| `DB_HOST` | PostgreSQL host | `postgres` |
| `DB_PORT` | PostgreSQL port | `5432` |
| `DB_NAME` | Database name | `inventory_db` |
| `DB_USER` | Database username | `inventory_user` |
| `DB_PASSWORD` | Database password | `inventory_secret` |
| `JWT_SECRET` | JWT signing secret | (set in secret) |
| `JWT_ISSUER` | JWT issuer claim | `enterprise-saas` |
| `JWT_EXPIRY` | Token expiry (seconds) | `3600` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka broker address | `kafka:9092` |

## Default Credentials

| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| user | user123 | USER |
| viewer | viewer123 | VIEWER |

## License

Proprietary - All rights reserved.
