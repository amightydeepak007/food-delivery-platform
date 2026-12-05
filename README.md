# Food Delivery Platform — Event-Driven Microservices Architecture

A scalable, distributed food delivery backend built with **Java**, **Spring Boot**, **Spring Cloud**, **Apache Kafka**, and **Docker**. Designed to demonstrate real-world microservices patterns including service discovery, centralized API routing, asynchronous event-driven workflows, and containerized local orchestration.

---

## 🏗️ System Architecture & Services

| Module | Responsibility | Key Patterns & Tech |
| :--- | :--- | :--- |
| **`discovery-server`** | Service registry for dynamic microservice discovery and health monitoring | Spring Cloud Netflix Eureka |
| **`api-gateway`** | Single entry point for client requests, routing, and cross-cutting concerns | Spring Cloud Gateway |
| **`user-service`** | Customer and partner profile management and authentication | Spring Boot, Spring Data JPA |
| **`restaurant-service`** | Restaurant onboarding, menu catalog, and availability management | Spring Boot, REST APIs |
| **`order-service`** | Order lifecycle orchestration, JPA auditing, and asynchronous payment state updates | Spring Boot, Kafka Consumer/Producer, JPA Auditing |
| **`payment-service`** | Payment processing and transaction status event publishing | Spring Boot, Event-Driven Messaging |
| **`delivery-service`** | Rider assignment, dispatch, and real-time delivery status tracking | Spring Boot, Kafka Events |
| **`notification-service`** | Asynchronous customer and restaurant alerts on order/payment/delivery events | Spring Boot, Event Listener |

---

## 🔄 End-to-End Event Flow

1. **Client Request:** Requests enter through **`api-gateway`**, which resolves target instances via **`discovery-server`**.
2. **Order Creation:** **`order-service`** persists the order (`PENDING` state) with audit metadata and publishes an `OrderEvent` to the message broker.
3. **Payment & Fulfillment:** **`payment-service`** processes the transaction and emits a payment response event consumed by **`order-service`** (`OrderPaymentResponseConsumer`) to transition order status.
4. **Dispatch & Alerts:** Confirmed orders trigger **`delivery-service`** assignment workflows and **`notification-service`** updates without blocking the main request thread.

---

## 🚀 Getting Started (Local Setup)

### Prerequisites
* **Java 17+**
* **Maven 3.8+** (or use the included `./mvnw` wrapper)
* **Docker & Docker Compose**

### 1. Start Infrastructure Dependencies
```bash
docker-compose up -d
```

### 2. Build All Microservices
```bash
./mvnw clean install -DskipTests
```

### 3. Run Services
Start **`discovery-server`** first, followed by **`api-gateway`** and the domain microservices (`user-service`, `restaurant-service`, `order-service`, `payment-service`, `delivery-service`, `notification-service`).

---

## 🛠️ Tech Stack
* **Backend:** Java, Spring Boot, Spring Cloud (Gateway, Eureka), Spring Data JPA
* **Messaging:** Apache Kafka
* **Containerization & Build:** Docker, Docker Compose, Maven Multi-Module
