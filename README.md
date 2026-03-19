# Spring Boot API Rate Limiter

A comprehensive Spring Boot application that implements API rate limiting with global exception handling and Mockito testing.

## Features

- **Rate Limiting**: Configurable rate limiting based on IP addresses
- **Global Exception Handling**: Centralized exception handling with custom error responses
- **Annotation-based Configuration**: Easy-to-use `@RateLimited` annotation for endpoints
- **Comprehensive Testing**: Unit tests using Mockito and integration tests
- **Thread-safe**: Uses concurrent data structures for thread safety

## Project Structure

```
src/
├── main/java/com/example/apiratelimiter/
│   ├── ApiRateLimiterApplication.java          # Main application class
│   ├── annotation/
│   │   └── RateLimited.java                    # Annotation for rate-limited endpoints
│   ├── config/
│   │   ├── RateLimiterConfig.java              # Configuration properties
│   │   └── WebConfig.java                      # Web configuration
│   ├── controller/
│   │   └── ApiController.java                  # Sample API endpoints
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java         # Global exception handler
│   │   └── RateLimitExceededException.java     # Custom exception
│   ├── interceptor/
│   │   └── RateLimitInterceptor.java           # Rate limiting interceptor
│   └── service/
│       └── RateLimiterService.java             # Core rate limiting service
└── test/java/com/example/apiratelimiter/
    ├── config/
    │   └── TestConfig.java                     # Test configuration
    ├── controller/
    │   └── ApiControllerTest.java              # Integration tests
    └── service/
        └── RateLimiterServiceTest.java         # Unit tests
```

## Configuration

The rate limiter can be configured via `application.yml`:

```yaml
rate-limiter:
  enabled: true
  default-requests-per-minute: 60
  time-window-minutes: 1
```

## Usage

### Basic Rate Limiting

```java
@GetMapping("/api/protected")
@RateLimited(message = "Custom error message")
public ResponseEntity<String> protectedEndpoint() {
    return ResponseEntity.ok("Request successful!");
}
```

### Custom Status Code

```java
@GetMapping("/api/secure")
@RateLimited(message = "Rate limit exceeded", statusCode = 429)
public ResponseEntity<String> secureEndpoint() {
    return ResponseEntity.ok("Request successful!");
}
```

## Testing

Run the tests with:

```bash
mvn test
```

**Note**: For Java 25 compatibility, run tests with the experimental flag:

```bash
mvn test -Dnet.bytebuddy.experimental=true
```

All tests pass successfully with this configuration.

## Running the Application

```bash
mvn spring-boot:run
```

The application will start on port 8080 by default.

## API Endpoints

- `GET /api/public` - Public endpoint without rate limiting
- `GET /api/protected` - Rate-limited endpoint
- `GET /api/secure` - Rate-limited endpoint with custom error
- `GET /api/status` - Status endpoint

## Rate Limiting Algorithm

The implementation uses a sliding window approach:
- Tracks requests per IP address
- Resets counters when time window expires
- Thread-safe using `ConcurrentHashMap` and `AtomicInteger`
- Configurable requests per minute limit

## Error Response

When rate limit is exceeded:

```json
{
  "timestamp": "2026-03-19T20:10:47",
  "status": 429,
  "error": "Too Many Requests",
  "message": "Custom error message",
  "path": "/api/protected"
}
```

## Dependencies

- Spring Boot 3.2.0
- Spring Web
- Spring Validation
- Lombok
- Mockito (for testing)
- JUnit 5