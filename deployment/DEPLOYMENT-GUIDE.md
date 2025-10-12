# 🚀 Deployment Guide - Currency Alert Microservices

## 📋 Overview

Acest ghid te ajută să deploiezi toate microserviciile în mod coordonat, asigurându-te că JWT configuration este consistentă.

---

## 🔑 Configurare JWT - FOARTE IMPORTANT!

**Toate serviciile trebuie să folosească ACELAȘI JWT SECRET KEY!**

### De ce?

1. **Auth Service** generează JWT cu `SECRET_KEY_A`
2. **Alert Service** încearcă să valideze JWT cu `SECRET_KEY_B`
3. ❌ **Validarea eșuează** dacă `SECRET_KEY_A ≠ SECRET_KEY_B`

### ✅ Soluția: Environment Variables

Toate serviciile citesc din aceeași variabilă de mediu:

```yaml
# În toate application.yml
jwt:
  secret-key: ${JWT_SECRET_KEY}  # Citit din environment
```

---

## 🐳 Deployment cu Docker Compose

### Pas 1: Configurare environment variables

```bash
cd deployment/docker-compose

# Copiază template-ul
cp .env.example .env

# Editează .env cu valorile tale
nano .env
```

**Exemple de valori `.env`:**

```bash
# Development
JWT_SECRET_KEY=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
DATABASE_PASSWORD=password
```

```bash
# Production (generează random)
JWT_SECRET_KEY=$(openssl rand -base64 64)
DATABASE_PASSWORD=$(openssl rand -base64 32)
RABBITMQ_PASSWORD=$(openssl rand -base64 32)
```

### Pas 2: Build și start serviciile

```bash
# Start toate serviciile
docker-compose -f full-stack.yml up -d

# Sau start individual
docker-compose -f full-stack.yml up -d postgres
docker-compose -f full-stack.yml up database-migrations
docker-compose -f full-stack.yml up -d auth-service alert-service rate-service
```

### Pas 3: Verifică logs

```bash
# Logs pentru toate serviciile
docker-compose -f full-stack.yml logs -f

# Logs pentru un serviciu specific
docker-compose -f full-stack.yml logs -f auth-service
docker-compose -f full-stack.yml logs -f alert-service
```

### Pas 4: Verifică health

```bash
# Check dacă serviciile sunt healthy
docker-compose -f full-stack.yml ps

# Test endpoints
curl http://localhost:8081/actuator/health  # Auth Service
curl http://localhost:8082/actuator/health  # Alert Service
curl http://localhost:8083/actuator/health  # Rate Service
```

---

## 💻 Development Local (fără Docker)

### Pas 1: Setează environment variables

**Windows (PowerShell):**
```powershell
$env:JWT_SECRET_KEY="404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
$env:JWT_EXPIRATION_TIME="86400000"
$env:DATABASE_URL="jdbc:postgresql://localhost:15432/currency-db"
$env:DATABASE_USERNAME="postgres"
$env:DATABASE_PASSWORD="password"
```

**Linux/Mac:**
```bash
export JWT_SECRET_KEY="404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
export JWT_EXPIRATION_TIME="86400000"
export DATABASE_URL="jdbc:postgresql://localhost:15432/currency-db"
export DATABASE_USERNAME="postgres"
export DATABASE_PASSWORD="password"
```

**Sau creează un script `set-env.sh`:**
```bash
#!/bin/bash
export JWT_SECRET_KEY="404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970"
export JWT_EXPIRATION_TIME="86400000"
export DATABASE_URL="jdbc:postgresql://localhost:15432/currency-db"
export DATABASE_USERNAME="postgres"
export DATABASE_PASSWORD="password"

echo "✅ Environment variables set!"
```

Apoi:
```bash
source set-env.sh
```

### Pas 2: Start serviciile în ordine

```bash
# 1. Start PostgreSQL (via Docker sau local)
docker run -d -p 15432:5432 -e POSTGRES_DB=currency-db -e POSTGRES_PASSWORD=password postgres:16-alpine

# 2. Run database migrations
cd database-migrations
mvn spring-boot:run

# 3. Start Auth Service
cd ../auth-service
mvn spring-boot:run

# 4. Start Alert Service
cd ../alert-service
mvn spring-boot:run

# 5. Start Rate Service
cd ../rate-service
mvn spring-boot:run
```

---

## 🧪 Testing Flow

### 1. Register/Login prin Auth Service

```bash
# Register
curl -X POST http://localhost:8081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123"
  }'

# Login
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "password123"
  }'
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### 2. Folosește token-ul în Alert Service

```bash
# Salvează token-ul
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

# Get alerts
curl -X GET http://localhost:8082/api/v1/alerts \
  -H "Authorization: Bearer $TOKEN"

# Create alert
curl -X POST http://localhost:8082/api/v1/alerts \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "assetId": "uuid-of-btc",
    "targetRate": 50000.00,
    "direction": "ABOVE"
  }'
```

### 3. Verifică că JWT funcționează

Dacă primești răspuns **200 OK** → JWT este validat corect! ✅

Dacă primești **401 Unauthorized** → Verifică:
- Secret key-ul e identic în ambele servicii
- Token-ul nu a expirat
- Header-ul `Authorization: Bearer <token>` e corect

---

## 🔒 Security Best Practices

### 1. Generează secret key securizat

```bash
# Linux/Mac
openssl rand -base64 64

# Python
python3 -c "import secrets; print(secrets.token_urlsafe(64))"
```

### 2. Nu commitui secretele în Git

Adaugă în `.gitignore`:
```
.env
application-local.yml
**/application-secrets.yml
```

### 3. Folosește secrete diferite per environment

```bash
# Development
JWT_SECRET_KEY=dev-secret-key

# Staging
JWT_SECRET_KEY=staging-secret-key

# Production
JWT_SECRET_KEY=$(vault read secret/jwt-key)
```

### 4. Rotește secretele periodic

```bash
# Generează nou secret
NEW_SECRET=$(openssl rand -base64 64)

# Update în toate serviciile
# Restart serviciile
```

---

## 🐛 Troubleshooting

### Problem: JWT validation fails cu 401 Unauthorized

**Cauză:** Secret key diferit între servicii

**Soluție:**
```bash
# Verifică în fiecare serviciu
# Auth Service
curl http://localhost:8081/actuator/env | grep JWT_SECRET_KEY

# Alert Service
curl http://localhost:8082/actuator/env | grep JWT_SECRET_KEY

# Trebuie să fie IDENTICE!
```

### Problem: Token expired

**Cauză:** Token-ul a expirat (default: 24h)

**Soluție:**
- Login din nou pentru un token nou
- Sau mărește `JWT_EXPIRATION_TIME`

### Problem: Service nu pornește

**Cauză:** Environment variables lipsesc

**Soluție:**
```bash
# Verifică environment variables
printenv | grep JWT

# Sau în application logs
grep "JWT" logs/application.log
```

---

## 📊 Monitoring

### Check logs pentru JWT validation

```bash
# Auth Service - token generation
docker logs auth-service | grep "JWT"

# Alert Service - token validation
docker logs alert-service | grep "JWT authentication"
```

### Metrics

```bash
# Actuator metrics
curl http://localhost:8081/actuator/metrics
curl http://localhost:8082/actuator/metrics
```

---

## 🎯 Quick Reference

| Service | Port | Purpose |
|---------|------|---------|
| PostgreSQL | 15432 | Database |
| Redis | 6379 | Cache |
| RabbitMQ | 5672 | Message Queue |
| RabbitMQ Management | 15672 | Web UI |
| Auth Service | 8081 | Authentication |
| Alert Service | 8082 | User Alerts |
| Rate Service | 8083 | Crypto Rates |

**Environment Variables:**
- `JWT_SECRET_KEY` - TREBUIE identic în toate serviciile
- `JWT_EXPIRATION_TIME` - Token expiration (milliseconds)
- `DATABASE_URL` - PostgreSQL connection string
- `DATABASE_USERNAME` - DB user
- `DATABASE_PASSWORD` - DB password

---

**Last Updated:** October 12, 2025  
**Version:** 0.0.1-SNAPSHOT

