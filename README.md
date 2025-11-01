# Cryptocurrency Price Alert System

A microservices-based real-time cryptocurrency price alert system built with Spring Boot and event-driven architecture. The system monitors cryptocurrency prices and notifies users when their configured price thresholds are met.

![Architecture Diagram](https://i.imgur.com/ApXgubS.png)
![EmailSent](https://imgur.com/Jrw3knk.png)
## Core Features

- **Real-time Price Monitoring**: Continuous monitoring of cryptocurrency prices from external APIs
- **Event-Driven Architecture**: Redis Pub/Sub for instant service communication
- **Price Alerts**: User-configured thresholds with automatic notifications via RabbitMQ and email
- **JWT Authentication**: Secure authentication and authorization
- **Scalable Microservices**: Independently deployable and scalable services

## Services & Infrastructure

**Services:**
- **Auth Service** (8081): User authentication and JWT management
- **Alert Service** (8082): Alert management and threshold evaluation
- **Rate Service** (8083): Cryptocurrency price fetching and updates
- **Notification Service** (8084): Email notifications via RabbitMQ consumer

**Infrastructure:**
- **PostgreSQL**: Persistent data storage
- **Redis**: Pub/Sub messaging for real-time events
- **RabbitMQ**: Message broker for asynchronous notifications

## Optimizations & Design Decisions

**Event-Driven Architecture:**
- Redis Pub/Sub eliminates polling overhead & tight coupling - Alert-service is instantly notified when prices update
- Loose coupling allows services to evolve independently

**Scalability:**
- Horizontal scaling ready - multiple Alert-service instances can subscribe to the same Redis channel
- Docker containerization ensures consistent deployment across environments

**Future Improvements:**
- Upgrade from Redis Pub/Sub to Redis Streams or Apache Kafka for guaranteed message delivery
- Circuit Breaker pattern for external API resilience

## Prerequisites

- Docker & Docker Compose
- Java 21 (for local development)
- Maven 3.9+ (for local development)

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

### 2. Start Infrastructure

```bash
cd deployment/docker-compose
docker compose -f infra.yml up -d
```

### 3. Run Database Migrations

```bash
cd deployment/docker-compose
docker compose -f database-migrations.yml up
```

### 4. Build and Start Services

```bash
cd deployment/docker-compose
docker compose -f services.yml build
docker compose -f services.yml up -d
```

## API Documentation

### 1. Register a user:
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'
```

### 2. Login to get JWT token:
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'
```

### 3. Create a price alert:
```bash
curl -X POST http://localhost:8082/api/alerts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "assetId":"BTC_ASSET_UUID",
    "targetRate":45000.00,
    "direction":"ABOVE"
  }'
```

### 4. Get all alerts:
```bash
curl -X GET http://localhost:8082/api/alerts \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 5. Update an alert:
```bash
curl -X PATCH http://localhost:8082/api/alerts/{alertId} \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{"targetRate":50000.00}'
```

### 6. Delete an alert:
```bash
curl -X DELETE http://localhost:8082/api/alerts/{alertId} \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## Technology Stack

- **Backend**: Spring Boot 3.5.6, Java 21
- **Database**: PostgreSQL 16
- **Messaging**: Redis 7 (Pub/Sub), RabbitMQ
- **Authentication**: JWT
- **Containerization**: Docker & Docker Compose
- **Build Tool**: Maven 3.9
