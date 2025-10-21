# Cryptocurrency Price Alert System

![Architecture Diagram](https://i.imgur.com/ApXgubS.png)

## Overview

A microservices-based real-time cryptocurrency price alert system built with Spring Boot and event-driven architecture. The system monitors cryptocurrency prices and notifies users when their configured price thresholds are met.

### Core Features

- **Real-time Price Monitoring**: Rate-service fetches cryptocurrency prices from external APIs at configurable intervals
- **Event-Driven Communication**: Redis Pub/Sub enables instant notification between services when prices update
- **User Alerts**: Alert-service evaluates user-configured price thresholds and triggers notifications
- **JWT Authentication**: Secure authentication and authorization using JWT tokens
- **Scalable Architecture**: Microservices can be independently scaled and deployed

### Architecture Highlights

**Services:**
- **Auth Service** (Port 8081): User authentication and JWT token management
- **Alert Service** (Port 8082): Manages user price alerts and evaluates thresholds
- **Rate Service** (Port 8083): Fetches and updates cryptocurrency prices from external APIs

**Infrastructure:**
- **PostgreSQL**: Persistent storage for users, crypto assets, and alerts
- **Redis**: Pub/Sub messaging and caching layer
- **RabbitMQ**: Message queue for asynchronous notifications

### Optimizations & Design Decisions

**Event-Driven Architecture:**
- Redis Pub/Sub eliminates polling overhead & tight coupling - Alert-service is instantly notified when prices update
- Loose coupling allows services to evolve independently

**Scalability:**
- Horizontal scaling ready - multiple Alert-service instances can subscribe to the same Redis channel
- Docker containerization ensures consistent deployment across environments

**Future Improvements:**
- Upgrade from Redis Pub/Sub to Redis Streams or Apache Kafka for guaranteed message delivery
- Add Circuit Breaker pattern for external API calls (Resilience4j)

## Prerequisites

- Docker & Docker Compose
- Java 21 (for local development)
- Maven 3.9+ (for local development)

## Quick Start

### 1. Configure Environment Variables

Create the `.env` file from the provided template:

```powershell
cd deployment/docker-compose
```

The `.env` file contains all necessary configuration including:
- JWT secrets and expiration times
- Database connection details
- Redis configuration
- CoinMarketCap API credentials
- Service ports

**Note:** The `CRYPTO_API_KEY` in the template is a demo key. For production use, obtain your own API key from [CoinMarketCap API](https://coinmarketcap.com/api/).

```bash

#Replace with your own values:
JWT_SECRET_KEY=
JWT_EXPIRATION_TIME=
JWT_REFRESH_EXPIRATION_TIME=

DATABASE_HOST=currency-postgres
DATABASE_PORT=5432
DATABASE_NAME=currency-db
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=password
DATABASE_URL=jdbc:postgresql://postgres:5432/currency-db

REDIS_HOST=redis
REDIS_PORT=6379

RABBITMQ_HOST=rabbitmq
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest

CRYPTO_API_BASE_URL=https://pro-api.coinmarketcap.com/v1
CRYPTO_API_HEADER=
CRYPTO_API_KEY=
CRYPTO_UPDATE_INTERVAL=5

AUTH_SERVICE_PORT=8081
ALERT_SERVICE_PORT=8082
RATE_SERVICE_PORT=8083

```

### 2. Start Infrastructure

```bash
cd deployment/docker-compose
docker-compose -f infra.yml up -d
```

This starts PostgreSQL, Redis, and RabbitMQ containers.

### 3. Run Database Migrations


```bash
cd deployment/docker-compose
docker-compose -f database-migrations.yml up
```

### 4. Build and Start Services

**Option Docker Compose (Recommended)**

```bash
cd deployment/docker-compose
docker-compose -f services.yml build
docker-compose -f services.yml up -d
```


### 5. Verify Services

```bash
# Check all services are running
docker ps

# View Rate Service logs (should see crypto price updates)
docker logs -f rate-service

# View Alert Service logs (should see received events)
docker logs -f alert-service
```

## API Endpoints

### Auth Service (Port 8081)
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token

### Alert Service (Port 8082)
- `GET /api/alerts` - Get all user alerts (requires JWT)
- `POST /api/alerts` - Create new alert (requires JWT)
- `PUT /api/alerts/{id}` - Update alert (requires JWT)
- `DELETE /api/alerts/{id}` - Delete alert (requires JWT)

### Rate Service (Port 8083)
- Runs scheduled task every 5 minutes to update cryptocurrency prices
- Publishes events to Redis Pub/Sub channel `crypto:price:updates`

## Testing the System

1. **Register a user:**
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'
```

2. **Login to get JWT token:**
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","password":"password123"}'
```

3. **Create a price alert:**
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

4. **Watch the logs** to see when the alert triggers:
```bash
docker logs -f alert-service | findstr "ALERT TRIGGERED"
```

## Development

### Build Shared Library

```bash
cd jwt-security-lib
mvn clean install
```

## Technology Stack

- **Backend Framework**: Spring Boot 3.5.6
- **Language**: Java 21
- **Database**: PostgreSQL 16
- **Cache/Messaging**: Redis 7
- **Message Queue**: RabbitMQ (future use)
- **Containerization**: Docker & Docker Compose
- **Build Tool**: Maven 3.9
- **Authentication**: JWT (JSON Web Tokens)
- **ORM**: Hibernate/JPA
- **Database Migration**: Flyway

## License

This project is developed for educational and portfolio purposes.

