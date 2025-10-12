# JWT Security Library

Shared JWT authentication and authorization library for Currency Alert microservices.

## 📦 Features

- ✅ JWT token generation and validation
- ✅ Automatic authentication filter configuration
- ✅ Spring Security integration
- ✅ Easy username/user extraction from SecurityContext
- ✅ Auto-configuration via Spring Boot starter
- ✅ Configurable via `application.yml`

## 🚀 Usage

### 1. Add dependency to your microservice

Add to `pom.xml`:

```xml
<dependency>
    <groupId>dev.adrianaparaschivei</groupId>
    <artifactId>jwt-security-lib</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

### 2. Install the library locally (for development)

```bash
cd jwt-security-lib
mvn clean install
```

### 3. Configure JWT properties

Add to `application.yml`:

```yaml
jwt:
  secret-key: ${JWT_SECRET_KEY:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}
  expiration-time: ${JWT_EXPIRATION_TIME:86400000}  # 24 hours
  refresh-expiration-time: ${JWT_REFRESH_EXPIRATION_TIME:604800000}  # 7 days
```

### 4. Implement UserDetailsService

Each service must provide a `UserDetailsService` bean:

```java
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    
    private final UserRepository userRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Load user from database
        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRole().name())
                .build();
    }
}
```

### 5. Configure Security

```java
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
                .requestMatchers("/api/v1/public/**").permitAll()
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) 
            throws Exception {
        return config.getAuthenticationManager();
    }
}
```

## 💡 Using in Controllers

### Get current authenticated username

```java
@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<List<AlertDto>> getMyAlerts() {
        // Get current user's email from SecurityContext
        String userEmail = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new UnauthorizedException("User not authenticated"));
        
        List<AlertDto> alerts = alertService.getAlertsByUserEmail(userEmail);
        return ResponseEntity.ok(alerts);
    }

    @PostMapping
    public ResponseEntity<AlertDto> createAlert(@RequestBody CreateAlertRequest request) {
        String userEmail = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new UnauthorizedException("User not authenticated"));
        
        AlertDto alert = alertService.createAlert(userEmail, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(alert);
    }
}
```

### Using @AuthenticationPrincipal

```java
@GetMapping("/me")
public ResponseEntity<UserDto> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
    String email = userDetails.getUsername();
    // ... get user info
    return ResponseEntity.ok(userDto);
}
```

## 🔧 API Reference

### JwtService

```java
// Extract username from token
String username = jwtService.extractUsername(token);

// Extract custom claim
String claim = jwtService.extractClaim(token, "customClaim");

// Generate token
String token = jwtService.generateToken(userDetails);

// Generate token with extra claims
Map<String, Object> claims = Map.of("userId", userId, "role", role);
String token = jwtService.generateToken(claims, userDetails);

// Validate token
boolean isValid = jwtService.isTokenValid(token, userDetails);

// Check if expired
boolean expired = jwtService.isTokenExpired(token);
```

### SecurityUtils

```java
// Get current username
Optional<String> username = SecurityUtils.getCurrentUsername();

// Get current UserDetails
Optional<UserDetails> user = SecurityUtils.getCurrentUser();

// Check if authenticated
boolean authenticated = SecurityUtils.isAuthenticated();
```

## 📋 Example: Alert Service

Complete example of using this library in a microservice:

### 1. Add dependency to Alert Service `pom.xml`

```xml
<dependency>
    <groupId>dev.adrianaparaschivei</groupId>
    <artifactId>jwt-security-lib</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

### 2. Create UserDetailsService that loads from Auth Service DB

```java
@Service
@RequiredArgsConstructor
public class AlertUserDetailsService implements UserDetailsService {
    
    private final UserRepository userRepository; // from Auth Service domain
    
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRole().name())
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}
```

### 3. Configure Security

```java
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
                .anyRequest().authenticated() // All endpoints require authentication
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
```

### 4. Use in Controller

```java
@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<List<AlertDto>> getMyAlerts() {
        String userEmail = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new RuntimeException("Not authenticated"));
        
        return ResponseEntity.ok(alertService.getAlertsByUserEmail(userEmail));
    }

    @PostMapping
    public ResponseEntity<AlertDto> createAlert(@RequestBody CreateAlertRequest request) {
        String userEmail = SecurityUtils.getCurrentUsername()
                .orElseThrow(() -> new RuntimeException("Not authenticated"));
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(alertService.createAlert(userEmail, request));
    }
}
```

## 🔒 Security Best Practices

1. **Never hardcode JWT secret** - use environment variables
2. **Use strong secrets** - at least 256 bits (32 bytes) for HS256
3. **Set appropriate expiration times** - balance security and UX
4. **Use HTTPS in production** - JWT tokens are bearer tokens
5. **Validate tokens on every request** - this library does it automatically
6. **Store tokens securely on client** - use httpOnly cookies when possible

## 🛠️ Development

### Build the library

```bash
mvn clean install
```

### Run tests

```bash
mvn test
```

## 📄 License

Part of Currency Alert Microservices Project

## 👨‍💻 Author

Adriana Paraschivei

