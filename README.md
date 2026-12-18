# 🍔 Food Delivery Platform — Event-Driven Microservices Architecture

A production-style, distributed food delivery platform built with **Java 21**, **Microservices**, **Spring Boot**, **Spring Cloud**, **Apache Kafka**, **PostgreSQL**, **Redis**, and **Docker**.

This project demonstrates real-world distributed systems patterns—including dynamic service discovery, centralized API routing, event-driven saga workflows, idempotency protection, circuit breakers, and asynchronous notifications—paired with a frontend UI for end-to-end order placement and live tracking.

---

## 🏗️ System Architecture & Services

```text
                        ┌──────────────────────┐
                        │    UI Application    │
                        └──────────┬───────────┘
                                   │ HTTP
                                   ▼
┌───────────────────┐   ┌──────────────────────┐
│ discovery-server  │◄──┤     api-gateway      │
│  (Eureka :8761)   │   │   (Spring Gateway)   │
└─────────▲─────────┘   └──────────┬───────────┘
          │                        │ Routes (/api/**)
          │       ┌────────────────┼────────────────┬────────────────┐
          │       ▼                ▼                ▼                ▼
          │ ┌───────────┐   ┌─────────────┐  ┌─────────────┐  ┌──────────────┐
          ├─┤   user-   │   │ restaurant- │  │   order-    │  │   payment-   │
          │ │  service  │   │   service   │  │   service   │  │   service    │
          │ │  (:8081)  │   │             │  │   (:8083)   │  │              │
          │ └─────▲─────┘   └─────────────┘  └──────┬──────┘  └──────┬───────┘
          │       │                                 │                │
          │       │         ┌───────────────────────┴────────────────┘
          │       │         ▼
          │       │  ┌───────────────────────────────────────────────┐
          │       └──┤         Apache Kafka (Event Bus)              │
          │          │  order.created | order.paid | order.delivered │
          │          └───────┬───────────────────────────┬───────────┘
          │                  ▼                           ▼
          │          ┌──────────────┐            ┌───────────────┐
          └──────────┤  delivery-   │            │ notification- │
                     │   service    │            │    service    │
                     └──────────────┘            └───────────────┘
```

### Microservices Overview

| Module | Default Port | Responsibility | Key Patterns & Tech |
| :--- | :--- | :--- | :--- |
| **`discovery-server`** | `8761` | Service registry for dynamic microservice discovery & health checks | Spring Cloud Netflix Eureka |
| **`api-gateway`** | `8080` | Single entry point for client requests, load-balanced routing & filters | Spring Cloud Gateway |
| **`user-service`** | `8081` | Customer/partner profiles, authentication & loyalty point updates | Spring Boot, JPA, Kafka Consumer |
| **`restaurant-service`** | `8082` | Restaurant onboarding, menu catalog & item availability | Spring Boot, Spring Data JPA |
| **`order-service`** | `8083` | Order lifecycle orchestration, auditing, idempotency & circuit breaking | Spring Boot, Kafka, Redis, Resilience4j |
| **`payment-service`** | `8084` | Payment processing & transaction status event publishing | Spring Boot, Kafka Producer/Consumer |
| **`delivery-service`** | `8085` | Rider assignment, dispatch & real-time GPS coordinate tracking | Spring Boot, Kafka Events |
| **`notification-service`** | `8086` | Asynchronous email/template alerts on order & delivery milestones | Spring Boot, Thymeleaf, Kafka Listener |
| **`ui-application`** | `3000` / `5173` | Web interface for browsing menus, placing orders & tracking delivery | Frontend Web App |

---

## 🔄 End-to-End Event-Driven Workflow

1. **API Entry & Routing:** Client requests enter through `api-gateway`, which resolves healthy service instances dynamically via `discovery-server`.
2. **Idempotent Order Creation:** `order-service` validates the `Idempotency-Key` (via Redis) to prevent duplicate in-flight orders, persists the order in `PENDING` state with JPA auditing, and publishes an event to Kafka.
3. **Payment & Resilience:** `payment-service` processes the transaction (protected by **Resilience4j Circuit Breaker** policies) and emits payment outcome events back to Kafka.
4. **Dispatch & Live Tracking:** Confirmed orders trigger `delivery-service` to assign a rider and publish status/location updates (`DELIVERED`, rider details, coordinates).
5. **Non-Blocking Alerts & Loyalty:** `notification-service` renders dynamic database-backed Thymeleaf templates (`ORDER_STATUS_UPDATE`) to email customers, while `user-service` (`user-loyalty-group`) updates customer loyalty state asynchronously.

---

## 🚀 Step-by-Step Local Setup Guide

### Prerequisites
Ensure you have the following installed on your machine:
* **Java 21+** *(required if Virtual Threads are enabled)* or **Java 17+**
* **Maven 3.8+** (or use the included `./mvnw` wrapper)
* **Docker & Docker Compose** (for PostgreSQL, Apache Kafka cluster, Redis, and Mailpit/SMTP)
* **Node.js 18+ & npm** *(if running `ui-application`)*

---

### Step 1: Clone the Repository
```bash
git clone https://github.com
cd food-delivery-app
```

---

### Step 2: Start Infrastructure Dependencies
Start PostgreSQL databases, the 3-node Kafka cluster (`localhost:9092,9094,9095`), Redis, and supporting containers:
```bash
docker compose up -d
```
Verify all containers are healthy:
```bash
docker compose ps
```

---

### Step 3: Seed Required Notification Templates
Before placing an order, ensure the `ORDER_STATUS_UPDATE` template exists in `notification_service_db`:
```bash
docker compose exec postgres psql -U foodapp_user -d notification_service_db -c 'INSERT INTO notification_templates (notification_template_id, template_id, subject, body) VALUES (gen_random_uuid(), '\''ORDER_STATUS_UPDATE'\'', '\''Order #[[\${orderId}]] Update: [[\({status}]]'\'', '\''Hi [[\){customerName}]], your order for [[\({quantity}]]x [[\){itemName}]] from [[\({restaurantName}]] (₹[[\){totalAmount}]]) is now [[\({status}]]. [[\){message}]]'\'');'
```

---

### Step 4: Build All Microservices
Compile and package all modules from the root directory:
```bash
./mvnw clean install -DskipTests
```

---

### Step 5: Start Microservices in Order
Start the core infrastructure services first, followed by the domain services:

1. **Service Discovery:**
   ```bash
   ./mvnw -pl discovery-server spring-boot:run
   ```
   > Wait until Eureka is accessible at `http://localhost:8761`.

2. **API Gateway:**
   ```bash
   ./mvnw -pl api-gateway spring-boot:run
   ```

3. **Domain Microservices** *(run in separate terminals or via IntelliJ IDEA Services dashboard)*:
   ```bash
   ./mvnw -pl user-service spring-boot:run
   ./mvnw -pl restaurant-service spring-boot:run
   ./mvnw -pl order-service spring-boot:run
   ./mvnw -pl payment-service spring-boot:run
   ./mvnw -pl delivery-service spring-boot:run
   ./mvnw -pl notification-service spring-boot:run
   ```

4. **Frontend UI (Optional):**
   ```bash
   cd ui-application
   npm install
   npm run dev
   ```

---

## 🧪 Testing the End-to-End Flow

Once all services show as `UP` in the **Eureka Dashboard** (`http://localhost:8761`):

1. **Create a User & Restaurant/Menu Item** via `POST /api/users` and `POST /api/restaurants` through the API Gateway (`http://localhost:8080`).
2. **Place an Order** via `POST /api/orders` (include a unique `Idempotency-Key` header):
   ```bash
   curl -X POST http://localhost:8080/api/orders \
     -H "Content-Type: application/json" \
     -H "Idempotency-Key: \$(uuidgen)" \
     -d '{
       "userId": "<USER_UUID>",
       "restaurantId": "<RESTAURANT_UUID>",
       "itemName": "Paneer Tikka",
       "quantity": 2,
       "totalAmount": 500
     }'
   ```
3. **Simulate Edge Cases:** Test resilience and failure handling by passing `"simulateOutOfStock": true` or `"simulatePaymentFailure": true` in the order payload.

---

## 🛠️ Tech Stack

* **Language & Framework:** Java 21 (Virtual Threads), Spring Boot 3.x, Spring Cloud (Gateway, Netflix Eureka)
* **Data & Caching:** PostgreSQL (Database-per-Service), Spring Data JPA, Redis (Idempotency & Distributed Locking)
* **Event Streaming:** Apache Kafka (Multi-broker cluster, JSON Serialization, Consumer Groups)
* **Resilience & Templating:** Resilience4j (Circuit Breaker), Thymeleaf (Dynamic Notification Templates)
* **DevOps & Tooling:** Docker, Docker Compose, Maven Multi-Module

---

## 🔧 Troubleshooting

* **Gateway `Connection refused` to LAN IP (`192.168.x.x`):** Ensure `eureka.instance.hostname=localhost` and `eureka.instance.prefer-ip-address=false` are set in local `application.yml` files so Wi-Fi IP changes don't leave stale entries in Eureka.
* **`Duplicate request in flight`:** Caused by reusing an `Idempotency-Key` while a request is still processing or stuck in Redis. Generate a new UUID per request or clear the lock key in Redis.

---

## ☸️ Kubernetes & Multi-Environment Helm Deployment

The platform includes a parameterized Helm chart (`helm/food-delivery-platform/`) and a centralized containerization setup supporting **Local**, **Dev**, **SIT**, **UAT**, and **Prod** environments.

### Containerization Strategy
- **Backend Microservices (`./Dockerfile`):** A single parameterized Java 21 runtime image (`eclipse-temurin:21-jre-alpine` with ZGC) shared across all 8 Spring Boot services via `--build-arg SERVICE_NAME=<module>`.
- **Frontend (`./ui-application/Dockerfile`):** Multi-stage Node 20 + Vite build packaged into a lightweight Nginx Alpine image.

### Environment Configurations
- `values-local.yaml` — Single-replica pods with in-cluster PostgreSQL, Redis, KRaft Kafka, Mailpit, and `256Mi` JVM heap caps for local clusters (Docker Desktop / Minikube / Kind).
- `values-dev.yaml` / `values-sit.yaml` — Shared cluster testing with `ghcr.io` tagged images and NGINX Ingress routing.
- `values-uat.yaml` / `values-prod.yaml` — High-availability multi-replica deployments (`2–3` replicas), TLS-enabled Ingress, and external managed databases/brokers (`infra.*.enabled=false`).

### One-Command Local Kubernetes Deployment
```bash
./deploy-local.sh
```
This script builds all Maven JARs, constructs all 9 Docker images, loads them into your local Kubernetes context, and installs the Helm release into the `food-delivery` namespace.

To deploy to a specific environment manually:
```bash
helm upgrade --install food-delivery ./helm/food-delivery-platform \
  -f ./helm/food-delivery-platform/values-prod.yaml \
  --namespace food-delivery --create-namespace
```

---

## ⚙️ GitHub Actions CI/CD Pipeline

Every push or pull request to `main` triggers `.github/workflows/ci-cd.yml`:

1. **Helm Validation (`helm-lint`):** Lints all 5 environment values files (`local`, `dev`, `sit`, `uat`, `prod`) and dry-runs production manifest rendering.
2. **Maven Build (`build-maven`):** Compiles and verifies all Java 21 modules and shares compiled JAR artifacts across jobs.
3. **Parallel Container Builds (`build-backend-images` & `build-ui-image`):** Builds all 9 Docker images in parallel using Docker Buildx and pushes `:latest` and `:<git-sha>` tags to **GitHub Container Registry (`ghcr.io`)** on pushes to `main`.
