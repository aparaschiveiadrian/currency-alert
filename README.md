# 💰 Currency Alert Platform

> A resilient, microservices-based system for real-time cryptocurrency price monitoring and automated alerts.

![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)
![Docker](https://img.shields.io/badge/Docker-Compose-blue.svg)
![Architecture](https://img.shields.io/badge/Architecture-Microservices-purple.svg)

## 📖 Overview

**Currency Alert** is a distributed platform designed to help traders and crypto enthusiasts track market movements without gluing their eyes to charts. Users can define custom price targets for various cryptocurrencies and receive instant email notifications when those targets are hit.

The system is built using a **modern Microservices Architecture**, ensuring scalability, fault tolerance, and separation of concerns. It leverages **Redis Pub/Sub** for low-latency internal communication, **RabbitMQ** for reliable message delivery, and **Resilience4j** for robust failure handling.
![Showcase-alert](https://imgur.com/CWS8rQ7.png)
![Showcase-market-home](https://imgur.com/qc9tMXr.png)
![Showcase-market-asset](https://imgur.com/JgJbmXj.png)
### Architecture Diagram
![Architecture Diagram](https://i.imgur.com/ApXgubS.png)
![Architecture Improvements](https://imgur.com/mGbNc1z.png)


---

## 🏗️ Architecture

The system consists of 5 core microservices orchestrated via Docker Compose:

| Service | Description | Port | Tech Highlights |
| :--- | :--- | :--- | :--- |
| **API Gateway** | Entry point for all external requests. Handles routing and filtering. | `:8090` | Spring Cloud Gateway MVC |
| **Auth Service** | Manages user registration, login, and JWT token issuance. | `:8081` | Spring Security, JWT, BCrypt |
| **Rate Service** | Periodically fetches real-time crypto prices, persists them, and broadcasts updates via Redis. | `:8083` | Scheduler, PostgreSQL, **Redis Pub/Sub** |
| **Alert Service** | Consumes real-time price stream from Redis and checks user active alerts. Triggers notifications via RabbitMQ. | `:8082` | **Redis Listener**, RabbitMQ Producer |
| **Notification Service** | Handles email delivery with resilience patterns (Circuit Breaker). | `:8084` | RabbitMQ Consumer, JavaMail, Resilience4j |

### High-Level Flow
1. **Rate Service** updates prices at configurable intervals (e.g., every 5 mins) and saves them to PostgreSQL.
2. It simultaneously broadcasts a **CryptoPriceUpdatedEvent** via **Redis Pub/Sub** (Low Latency).
3. **Alert Service** subscribes to Redis channel, receives the update instantly, and checks active user alerts in memory/DB.
4. If a target is met, an **AlertTriggeredEvent** is published to **RabbitMQ** (Reliable Messaging).
5. **Notification Service** consumes the event and attempts to send an email via SMTP.
6. If SMTP fails, the **Circuit Breaker** initiates a fallback mechanism (saving to DB + exponential backoff retry).

![EmailSent](https://imgur.com/Jrw3knk.png)

---

## 🛠️ Technology Stack

- **Core:** Java 21, Spring Boot 3.5.x
- **Data:** PostgreSQL 16 (Relational DB)
- **Messaging (Internal):** Redis Pub/Sub (Fast, ephemeral updates)
- **Messaging (Async):** RabbitMQ (Reliable, event-driven communication)
- **Security:** Spring Security 6, JWT (Stateless Authentication)
- **Resilience:** Resilience4j (Circuit Breaker, Retry)
- **Infrastructure:** Docker, Docker Compose
- **Migrations:** Flyway
- **Build Tool:** Maven

---

## 🚀 Getting Started

### Prerequisites
- **Docker Desktop** installed and running.
- **Java 21 JDK** (optional, for local development).

## Setup

### 1. Configure Environment Variables

Create a `.env` file in `deployment/docker-compose/`:

```bash
# JWT Configuration
JWT_SECRET_KEY=your-secret-key
JWT_EXPIRATION_TIME=86400000
JWT_REFRESH_EXPIRATION_TIME=604800000

# Database Configuration
DATABASE_HOST=currency-postgres
DATABASE_PORT=5432
DATABASE_NAME=currency-db
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=password
DATABASE_URL=jdbc:postgresql://currency-postgres:5432/currency-db

# Redis Configuration
REDIS_HOST=currency-redis
REDIS_PORT=6379

# RabbitMQ Configuration
RABBITMQ_HOST=currency-rabbitmq
RABBITMQ_PORT=5672
RABBITMQ_USER=admin
RABBITMQ_PASS=admin

# Crypto API (CoinMarketCap)
CRYPTO_API_BASE_URL=https://pro-api.coinmarketcap.com/v1
CRYPTO_API_HEADER=X-CMC_PRO_API_KEY
CRYPTO_API_KEY=your-api-key
CRYPTO_UPDATE_INTERVAL=300000

# Service Ports
AUTH_SERVICE_PORT=8081
ALERT_SERVICE_PORT=8082
RATE_SERVICE_PORT=8083
NOTIFICATION_SERVICE_PORT=8084

# Email Configuration
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password
```

**Note:** Obtain your API key from [CoinMarketCap API](https://coinmarketcap.com/api/). For Gmail, use an [App Password](https://support.google.com/accounts/answer/185833).

### 2. Installation & Running

1. **Clone the repository**
   ```bash
   git clone https://github.com/Start-a-Project-Uva/currency-alert.git
   cd currency-alert
   ```

2. **Start the Platform**
   We use a unified Docker Compose command to initialize infrastructure, run migrations, and start services in the correct order:

   ```bash
   cd deployment/docker-compose
   docker-compose -f infra.yml -f database-migrations.yml -f services.yml up -d --build
   ```

   _Note: The first run may take a few minutes to download images and build JARs._

### Stopping the Platform
To stop all services and remove containers (preserving data):
```bash
docker-compose -f infra.yml -f database-migrations.yml -f services.yml down
```

To stop and **reset all data** (clean slate):
```bash
docker-compose -f infra.yml -f database-migrations.yml -f services.yml down -v
```

### 3. Observability Stack (Optional - Recommended for Production)

Start **Grafana Loki** for centralized logging and **Prometheus** for metrics:

```bash
cd deployment/docker-compose
docker-compose -f observability.yml up -d
```

**Access:**
- **Grafana (Logs + Dashboards):** http://localhost:3000 (admin/admin)
- **Prometheus (Metrics):** http://localhost:9090
- **Loki API:** http://localhost:3100

**Features:**
- Centralized logging from all 5 microservices
- Real-time log streaming and filtering
- Pre-built dashboards for service logs
- Metrics collection from Spring Boot Actuator
- LogQL queries for advanced log analysis

---

## 🔌 API Documentation
All external requests must be routed through the **API Gateway** running on port `8090`. The Gateway handles routing, load balancing, and simple rewrites.

**Base URL:** `http://localhost:8090`

A complete Postman Collection is available in the repository for testing all endpoints.  
📂 **Location:** `./api-collection/Currency_Alert_Platform.postman_collection.json`

### 🛡️ Authentication (Auth Service)
_Routes all requests starting with `/register` and `/login` to Auth Service._

| Method | Endpoint | Description | Auth Required |
| :--- | :--- | :--- | :--- |
| `POST` | `/register` | Register a new user account. | ❌ No |
| `POST` | `/login` | Authenticate and receive a JWT Bearer Token. | ❌ No |

### 🔔 Alerts (Alert Service)
_Routes all requests starting with `/alerts` to Alert Service._  
**Note:** All endpoints require a valid JWT token in the `Authorization` header: `Bearer <token>`.

| Method | Endpoint | Description | Payload Example |
| :--- | :--- | :--- | :--- |
| `POST` | `/alerts` | Create a new price alert. | `{"assetId": "d290f1ee-...", "targetRate": 65000, "direction": "ABOVE"}` |
| `GET` | `/alerts` | List all my active alerts. | - |
| `PATCH` | `/alerts/{id}` | Update an existing alert. | `{"targetRate": 66000, "direction": "ABOVE"}` |
| `DELETE` | `/alerts/{id}` | Delete a specific alert. | - |

### 📊 Market Data (Rate Service)
_Routes all requests starting with `/assets` to Rate Service (Public Data)._

| Method | Endpoint | Description | Query Params |
| :--- | :--- | :--- | :--- |
| `GET` | `/assets` | Get paginated list of available assets. | `?page=0&size=10` |
| `GET` | `/assets/{symbol}` | Get details for a specific asset (e.g., BTC). | - |
| `GET` | `/assets/search` | Search assets by name or code. | `?query=bitcoin` |

### 📈 Service Health & Monitoring
_Direct access to microservices metrics (if exposed via Gateway or locally)._

| Service | Local URL | Gateway URL | Description |
| :--- | :--- | :--- | :--- |
| **Notification Health** | `:8084` | - | Check Circuit Breaker status & pending emails queue. |

---

## 🛡️ Resilience & Engineering Decisions

### Circuit Breaker Implementation
The **Notification Service** implements the Circuit Breaker pattern to handle SMTP server failures gracefully.
- **Problem:** If the Email Server goes down, standard retries would flood the queue and consume memory.
- **Solution:** 
    - The Circuit Breaker detects failures and "opens" the circuit.
    - Failed notifications are diverted to a `pending_notifications` database table (Fallback).
    - The message is ACK-ed from RabbitMQ to prevent queue blocking.
    - A **Scheduled Retry Job** with exponential backoff attempts to resend pending emails once the circuit closes.

---

## 📂 Project Structure

```bash
currency-alert/
├── api-gateway/            # Entry point & routing
├── auth-service/           # User identity management
├── alert-service/          # Business logic for alerts
├── rate-service/           # Price fetching & persistence
├── notification-service/   # Email delivery system
├── database-migrations/    # Centralized Flyway migrations
├── deployment/             # Docker Compose configurations
│   └── docker-compose/
│       ├── infra.yml       # DB, Redis, RabbitMQ
│       └── services.yml    # Java microservices
├── api-collection/         # Postman collection for testing
├── load_test.py            # Performance & load testing script
└── docs/                   # Interview preparation materials
    ├── INTERVIEW_PREP_BLOOMBERG.md          # Complete prep guide
    ├── INTERVIEW_QA_PRACTICE.md             # Q&A practice scenarios
    ├── LOAD_TESTING_GUIDE.md                # Testing instructions
    ├── ARCHITECTURE_FLOW_DIAGRAMS.md        # Visual flow diagrams
    ├── TECHNICAL_DECISIONS_TRADEOFFS.md     # Decision justifications
    └── INTERVIEW_QUICK_REFERENCE.md         # Day-of cheat sheet
```

---

## 🎯 Interview Preparation & Testing

This project includes comprehensive documentation for technical interviews:

### 📚 Documentation
- **[Interview Prep Guide](./INTERVIEW_PREP_BLOOMBERG.md)** - Complete system flow analysis, STAR stories, and quantified metrics
- **[Q&A Practice](./INTERVIEW_QA_PRACTICE.md)** - Common interview questions with 60-90 second responses
- **[Load Testing Guide](./LOAD_TESTING_GUIDE.md)** - Performance validation and failure scenario testing
- **[Architecture Diagrams](./ARCHITECTURE_FLOW_DIAGRAMS.md)** - Visual flow charts for explaining system design
- **[Technical Decisions](./TECHNICAL_DECISIONS_TRADEOFFS.md)** - Redis vs Kafka, RabbitMQ patterns, Circuit Breaker rationale
- **[Quick Reference](./INTERVIEW_QUICK_REFERENCE.md)** - Day-of-interview cheat sheet with key metrics

### 🧪 Load Testing

Run performance and resilience tests:

```bash
# Install dependencies
pip install requests

# Run automated tests
python load_test.py

# Expected metrics:
# - Alert Creation p95: <200ms
# - Price Update Latency: <5ms
# - Email Send Time: <2s
# - Throughput: 15+ alerts/sec
```

**Failure Scenario Testing:**
See [LOAD_TESTING_GUIDE.md](./LOAD_TESTING_GUIDE.md) for:
- Circuit Breaker validation (SMTP failure)
- Database failover testing
- RabbitMQ queue backlog scenarios
- Concurrent user simulation

### 📊 Key Metrics
- **Zero Message Loss:** Tested with 50 alerts during 15-minute SMTP outage
- **Sub-5ms Latency:** Redis Pub/Sub price propagation
- **96% Success Rate:** 50 concurrent alert creations
- **<10min Recovery:** Exponential backoff retry after service restoration
