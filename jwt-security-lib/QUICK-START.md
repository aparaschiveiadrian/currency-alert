# 🚀 Quick Start Guide - JWT Security Library

## Pașii pentru a folosi librăria în Alert Service

### **Pas 1: Instalează librăria local**

```bash
cd jwt-security-lib
mvn clean install
```

Acest comando va instala librăria în repository-ul local Maven (`~/.m2/repository`).

---

### **Pas 2: Creează Alert Service**

```bash
# Generează proiectul folosind Spring Initializr sau copiază structura din auth-service
```

Structură:
```
alert-service/
├── pom.xml
└── src/main/java/dev/adrianaparaschivei/alertservice/
    ├── AlertServiceApplication.java
    ├── config/
    │   └── SecurityConfiguration.java
    ├── controller/
    │   └── AlertController.java
    ├── model/
    │   ├── dto/
    │   │   ├── AlertDto.java
    │   │   └── CreateAlertRequest.java
    │   └── entity/
    │       └── Alert.java
    ├── repository/
    │   ├── AlertRepository.java
    │   └── UserRepository.java  (pentru UserDetailsService)
    ├── service/
    │   ├── AlertService.java
    │   ├── impl/
    │   │   └── AlertServiceImpl.java
    │   └── UserDetailsServiceImpl.java
    └── exception/
        └── UnauthorizedException.java
```

---

### **Pas 3: Adaugă dependency în `alert-service/pom.xml`**

```xml
<!-- JWT Security Library -->
<dependency>
    <groupId>dev.adrianaparaschivei</groupId>
    <artifactId>jwt-security-lib</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>

<!-- PostgreSQL Driver (pentru UserDetailsService) -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Spring Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
```

---

### **Pas 4: Configurează `application.yml`**

```yaml
spring:
  application:
    name: alert-service
  datasource:
    url: ${DATABASE_URL:jdbc:postgresql://localhost:15432/currency-db}
    username: ${DATABASE_USERNAME:postgres}
    password: ${DATABASE_PASSWORD:password}
    driver-class-name: org.postgresql.Driver
  jpa:
    show-sql: true
    hibernate:
      ddl-auto: none  # Managed by database-migrations
  flyway:
    enabled: false  # Migrations managed by database-migrations project

server:
  port: ${SERVER_PORT:8082}

# JWT Configuration (SAME as auth-service!)
jwt:
  secret-key: ${JWT_SECRET_KEY:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}
  expiration-time: ${JWT_EXPIRATION_TIME:86400000}
  refresh-expiration-time: ${JWT_REFRESH_EXPIRATION_TIME:604800000}
```

---

### **Pas 5: Creează UserDetailsService**

Alert Service trebuie să poată încărca useri din BD pentru a valida JWT-ul.

```java
package dev.adrianaparaschivei.alertservice.service;

import dev.adrianaparaschivei.alertservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRole())
                .build();
    }
}
```

**UserRepository:**
```java
package dev.adrianaparaschivei.alertservice.repository;

import dev.adrianaparaschivei.alertservice.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
}
```

**User Entity (doar pentru autentificare):**
```java
package dev.adrianaparaschivei.alertservice.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    
    @Id
    private UUID id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private String role;
}
```

---

### **Pas 6: Configurează Security**

```java
package dev.adrianaparaschivei.alertservice.config;

import dev.adrianaparaschivei.jwtsecurity.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                .anyRequest().authenticated()  // All requests require JWT
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
```

---

### **Pas 7: Creează Controller cu endpoints protejate**

```java
package dev.adrianaparaschivei.alertservice.controller;

import dev.adrianaparaschivei.alertservice.model.dto.AlertDto;
import dev.adrianaparaschivei.alertservice.model.dto.CreateAlertRequest;
import dev.adrianaparaschivei.alertservice.service.AlertService;
import dev.adrianaparaschivei.jwtsecurity.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<List<AlertDto>> getMyAlerts() {
        // Get current authenticated user's email from JWT
        String userEmail = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));

        List<AlertDto> alerts = alertService.getAlertsByUserEmail(userEmail);
        return ResponseEntity.ok(alerts);
    }

    @PostMapping
    public ResponseEntity<AlertDto> createAlert(@RequestBody CreateAlertRequest request) {
        String userEmail = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));

        AlertDto alert = alertService.createAlert(userEmail, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(alert);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AlertDto> updateAlert(
            @PathVariable UUID id,
            @RequestBody CreateAlertRequest request
    ) {
        String userEmail = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));

        AlertDto alert = alertService.updateAlert(id, userEmail, request);
        return ResponseEntity.ok(alert);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlert(@PathVariable UUID id) {
        String userEmail = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new RuntimeException("User not authenticated"));

        alertService.deleteAlert(id, userEmail);
        return ResponseEntity.noContent().build();
    }
}
```

---

### **Pas 8: Testează**

1. **Start database-migrations** (dacă nu ai rulat deja)
2. **Start auth-service** pe port 8081
3. **Start alert-service** pe port 8082

**Test flow:**

```bash
# 1. Login prin auth-service
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "user@example.com", "password": "password123"}'

# Răspuns: { "token": "eyJhbGciOiJIUzI1NiIsInR5cCI..." }

# 2. Folosește token-ul pentru Alert Service
curl -X GET http://localhost:8082/api/v1/alerts \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI..."

# 3. Creează alertă
curl -X POST http://localhost:8082/api/v1/alerts \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI..." \
  -H "Content-Type: application/json" \
  -d '{
    "assetId": "uuid-here",
    "targetRate": 50000.00,
    "direction": "ABOVE"
  }'
```

---

## ✅ Recap

**Ce am creat:**
1. ✅ **jwt-security-lib** - librărie comună pentru JWT
2. ✅ **Auto-configuration** - se configurează automat când e inclusă
3. ✅ **SecurityUtils** - helper pentru a obține user-ul curent
4. ✅ **JwtAuthenticationFilter** - validează automat JWT-ul din header

**Ce trebuie să faci în fiecare microserviciu:**
1. ✅ Adaugă dependency la `jwt-security-lib`
2. ✅ Configurează `jwt.*` properties (SAME SECRET KEY!)
3. ✅ Implementează `UserDetailsService`
4. ✅ Creează `SecurityConfiguration` cu `JwtAuthenticationFilter`
5. ✅ Folosește `SecurityUtils.getCurrentUsername()` în controllere

---

## 🎯 Următorii pași

1. Build și install librăria: `cd jwt-security-lib && mvn clean install`
2. Creează Alert Service urmând pașii de mai sus
3. Testează autentificarea

Vrei să creăm împreună Alert Service complet? 🚀

