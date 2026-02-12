# Java Service Starter Template

A Spring Boot starter template for building microservices. This is meant to be a solid foundation that you can actually use in production without having to reinvent the wheel every time you start a new service.

## Tech Stack

- Java 17 (LTS)
- Spring Boot 3.5.10
- Gradle (with wrapper)
- Lombok
- Jakarta Validation

## How to Run

Make sure you have Java 17 installed. Then:

```bash
# Build
./gradlew build

# Run
./gradlew bootRun
```

The service will start on port 8080. You can check if it's up:

```bash
curl http://localhost:8080/health
```

Should return `{"status":"UP"}`.

### Testing the Example Endpoint

```bash
curl -X POST http://localhost:8080/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user123", "value": 42}'
```

You'll get back a response with a `requestId` in the header and body. This request ID is useful for tracing requests across services.

### Running Tests

```bash
./gradlew test
```

## Design Decisions

I've structured this template based on what I've learned building services at scale. Here's why I made certain choices:

### Layered Architecture

Standard controller → service → repository pattern. Nothing fancy, but it works well when you have multiple people working on the same codebase. Controllers stay thin (just handle HTTP stuff), business logic lives in services, and DTOs are separate so you can change your API without touching internal models.

I used Java records for DTOs because they're immutable by default and cut down on boilerplate. Plus, they're perfect for this use case - just data carriers.

### Global Exception Handler

I put all exception handling in a `@RestControllerAdvice`. This was a game-changer in my previous projects - instead of every controller having try-catch blocks, you handle errors in one place. The error responses are consistent, which makes life easier for frontend teams.

It handles:
- Validation errors (returns field-level details)
- Malformed JSON
- 404s
- Method not allowed
- Generic fallback for anything unexpected

All errors return the same structure with an error code, message, and optional field errors. Makes debugging way easier.

### Request ID Filter

Every request gets a UUID that's:
1. Added to the response header (`X-Request-Id`)
2. Stored in MDC for logging
3. Cleaned up after the request

This is super useful when you're debugging issues in production. You can grep logs by request ID and see everything that happened for a single request. I've been burned by not having this before, so it's included by default.

### Input Validation

Using Jakarta Bean Validation annotations directly on the DTOs. The `@Valid` annotation on controller methods triggers validation, and the global exception handler formats the errors nicely. This way invalid data never makes it to your service layer.

### Configuration Choices

I set `spring.mvc.throw-exception-if-no-handler-found=true` so 404s go through our exception handler instead of Spring's default behavior. Also disabled static resource mapping since this is a microservice, not a web app.

### Package Structure

Organized by layer (controller, service, dto, etc.) rather than by feature. I've tried both approaches, and for a starter template, layer-based works better. Teams can reorganize later if they prefer feature-based.

## Assumptions and Trade-offs

Given this is a starter template (and time constraints), here's what I left out and why:

**No database** - Every service has different needs. Some use Postgres, some MongoDB, some DynamoDB. Adding JPA would lock teams into a specific approach. Better to let them add what they need.

**No security** - Security is super important but super context-dependent. Some services need OAuth, some JWT, some API keys. I left it out so teams can integrate their org's standard auth solution. Definitely add Spring Security before going to prod.

**Actuator commented out** - Actuator is great but needs careful configuration (which endpoints to expose, security, etc.). I left it commented in `build.gradle` - uncomment and configure it based on your monitoring setup.

**Basic logging** - Using Spring Boot defaults. Most orgs have their own logging standards (structured JSON, specific formats, etc.), so I kept it simple. You'll want to configure this to match your centralized logging.

**No Swagger/OpenAPI** - Some teams love it, some don't. Easy enough to add if you want it.

**No metrics** - Same story - different orgs use different tools (Prometheus, Datadog, New Relic). The request ID filter gives you a foundation for tracing, but you'll want to add metrics based on your infrastructure.

**No caching** - Too use-case specific. Add Spring Cache or Redis when you need it.

**Simple health check** - Just returns "UP". For production, you'll want to check dependencies (DB, external services) and add liveness/readiness probes. Actuator's health endpoint is better for this.

**No async processing** - Not every service needs it. Add `@Async` or message queues when you do.

**Basic tests** - Just the default Spring Boot test. Integration testing setup depends on what external dependencies you have.

## Future Improvements

If I were building this for real long-term use, here's what I'd prioritize:

### Must Have (Before Production)

1. **Structured logging** - JSON format with correlation IDs. Makes log aggregation way easier.

2. **Metrics** - Micrometer + Prometheus. You need to know if your service is healthy.

3. **Better health checks** - Liveness and readiness probes. Check DB connectivity, external service health, etc.

4. **Security** - Spring Security with JWT or OAuth. Rate limiting. Input sanitization.

5. **Secrets management** - Don't hardcode credentials. Use Vault or AWS Secrets Manager.

### Nice to Have

6. **API docs** - Swagger/OpenAPI. Makes onboarding easier.

7. **Database templates** - JPA setup, Flyway migrations, connection pooling config.

8. **External service clients** - HTTP client templates with retry logic and circuit breakers (Resilience4j).

9. **Caching** - Redis integration template.

10. **Integration tests** - TestContainers setup for testing with real dependencies.

11. **CI/CD templates** - GitHub Actions or GitLab CI configs.

12. **Docker** - Multi-stage Dockerfile, docker-compose for local dev.

13. **Message queues** - Kafka/RabbitMQ integration examples.

### Long-term

- Distributed tracing (OpenTelemetry)
- Feature flags
- GraphQL support
- gRPC templates
- Performance testing framework

## Project Structure

```
src/main/java/com/sugarfit/template/
├── config/          # Config classes (empty for now)
├── constant/        # Error codes, constants
├── controller/      # REST endpoints
├── dto/             # Request/response objects (records)
├── exception/       # Error handling
├── filter/          # Request ID filter
├── service/         # Business logic
└── util/            # Utilities (empty for now)
```

## Notes

- The request ID is automatically added to all responses. Use it for debugging.
- All errors go through the global exception handler for consistent responses.
- DTOs use validation annotations - invalid requests are rejected before hitting service layer.
- Keep controllers thin - business logic belongs in services.

## Contributing

If you're extending this template:
- Keep the package structure consistent
- Use records for DTOs
- Add validation annotations
- Make sure new endpoints get request ID tracking (should happen automatically via the filter)
- Update this README if you add significant features

---