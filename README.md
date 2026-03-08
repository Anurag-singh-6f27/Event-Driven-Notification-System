# Event-Driven Notification System

A production-style **event-driven notification microservice** built using **Spring Boot, Kafka, Redis, PostgreSQL, and React**.

This project demonstrates how modern backend systems process events asynchronously using a message broker, persist data reliably, and optimize reads using caching — all while providing a simple dashboard to interact with the system.

The goal of this project was to build something closer to **real production architecture**, rather than a simple CRUD application.

---

# Project Overview

Many modern systems (e-commerce, banking, social platforms) rely on **event-driven architectures** to process actions such as:

* order confirmations
* payment notifications
* user alerts
* system messages

Instead of processing everything synchronously inside an API request, the system **publishes events to a message broker** and processes them asynchronously.

This project simulates such a system.

A client sends a notification request → the API publishes an event → Kafka distributes the event → a consumer processes it → the notification is stored in the database → frequently accessed data is cached in Redis.

---

# System Architecture

```
Client (React Dashboard)
        │
        ▼
Spring Boot REST API
        │
        ▼
Kafka Producer
        │
        ▼
Kafka Topic (notification-topic)
        │
        ▼
Kafka Consumer
        │
        ▼
PostgreSQL (Persistent Storage)
        │
        ▼
Redis Cache (Fast Reads)
```

### Flow Explanation

1. A notification request is sent to the API.
2. The API **publishes an event to Kafka**.
3. Kafka stores the event in a topic.
4. A **Kafka consumer processes the event asynchronously**.
5. The notification is saved to PostgreSQL.
6. The result is cached in Redis to speed up future reads.
7. The React dashboard displays the results.

This architecture ensures:

* scalability
* fault tolerance
* asynchronous processing
* improved read performance through caching

---

# Technology Stack

## Backend

* **Java 24**
* **Spring Boot**
* **Spring Data JPA**
* **Apache Kafka**
* **PostgreSQL**
* **Redis**
* **Micrometer**
* **Prometheus**
* **Maven**

## Frontend

* **React (Vite)**
* **Axios**

## Infrastructure

* **Docker**
* **Docker Compose**

---

# Key Features

### Event-Driven Architecture

Instead of processing notifications directly inside the API request, the system publishes events to Kafka and processes them asynchronously.

This improves scalability and decouples services.

---

### Kafka Producer and Consumer

The API acts as a **Kafka producer**, while the backend service includes a **Kafka consumer** that processes incoming events.

---

### Idempotent Event Processing

Kafka guarantees **at-least-once delivery**, which means duplicate events can occur.

To prevent processing the same event multiple times, the system implements **idempotent consumers** using a `ProcessedEvent` table.

---

### Redis Cache (Cache-Aside Pattern)

Frequently accessed notifications are stored in Redis.

When fetching notifications:

1. Redis is checked first.
2. If cache miss → fetch from database.
3. Store result in Redis.

This reduces database load and improves performance.

---

### Dead Letter Queue (DLQ)

If event processing fails after retries, the event is sent to a **Dead Letter Topic** for investigation instead of being lost.

---

### Observability

The system exposes metrics using **Micrometer and Prometheus**.

Example metrics:

* notifications processed
* failed events
* DLQ counts

---

### Interactive React Dashboard

The React dashboard allows users to:

* publish notifications
* search notifications
* view database results
* view Redis cached data
* inspect Redis keys

This makes it easier to visualize how the system behaves.

---

# Project Structure

```
event-driven-notification-system
│
├── notification-service
│       ├── src
│       ├── pom.xml
│       └── application.yml
│
├── notification-dashboard
│       ├── src
│       ├── package.json
│       └── vite.config.js
│
├── docker-compose.yml
│
└── README.md
```

---

# Running the Project Locally

## Prerequisites

You will need the following installed:

* Java 24
* Maven
* Node.js
* Docker
* Docker Compose
* Git

---

# Step 1 — Clone the Repository

```
git clone https://github.com/YOUR_USERNAME/event-driven-notification-system.git
```

```
cd event-driven-notification-system
```

---

# Step 2 — Start Infrastructure

Start Kafka, PostgreSQL, and Redis using Docker.

```
docker-compose up -d
```

This will start:

| Service    | Port |
| ---------- | ---- |
| PostgreSQL | 5433 |
| Kafka      | 9092 |
| Redis      | 6379 |

---

# Step 3 — Run the Backend

Navigate to the backend service.

```
cd backend/notification-service
```

Run:

```
mvn spring-boot:run
```

The backend will start on:

```
http://localhost:8080
```

---

# Step 4 — Run the Frontend

Open another terminal.

```
cd frontend/notification-dashboard
```

Install dependencies:

```
npm install
```

Start the development server:

```
npm run dev
```

The dashboard will be available at:

```
http://localhost:5173
```

---

# Using the Dashboard

Once everything is running:

1. Open the dashboard.
2. Publish a notification.
3. Search for notifications by user.
4. View stored notifications.
5. Inspect Redis cache entries.

This allows you to see the **entire event pipeline working in real time**.

---

# Example API Request

```
POST /notifications
```

Example body:

```
{
  "userId": "101",
  "type": "EMAIL",
  "message": "Your order has been shipped"
}
```

---

# Future Improvements

Possible extensions to this project:

* authentication and authorization
* Kafka topic monitoring
* retry visualization dashboard
* distributed tracing
* Kubernetes deployment
* load testing

---

# Author

Built by Anurag Singh

If you found this project useful or interesting, feel free to connect or provide feedback.
