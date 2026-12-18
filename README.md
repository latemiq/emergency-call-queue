# Emergency Call Queue

Backend for registering emergency calls and dispatching them to operators, built **test-first** with Java 21 and Spring Boot.

> 🚧 Work in progress. The domain model and its tests are done; persistence and the REST API are next.

## Tech stack

- Java 21, Spring Boot 4
- JUnit 5, AssertJ
- PostgreSQL + Flyway, Testcontainers (integration tests)
- Maven (wrapper included)

## Domain model

Every call goes through a fixed lifecycle:

```
WAITING ──► ASSIGNED ──► IN_PROGRESS ──► CLOSED
   │                                       ▲
   └───────────────────────────────────────┘
          (e.g. a false alarm closed straight away)
```

- **`CallStatus`**: an enum state machine. `canTransitionTo()` uses an exhaustive `switch` with no `default`, so the compiler forces every new status to declare its allowed transitions.
- **`EmergencyCall`**: an encapsulated entity. The constructor is private and the static factory `register(...)` is the only way to create a call, so every call starts as `WAITING` with a generated id.
- **`IllegalCallTransitionException`**: a domain exception for transitions the state machine does not allow.
- The current time is passed in (`Instant now`) instead of calling `Instant.now()` inside, which keeps the code deterministic and easy to test.

## Running the tests

```bash
./mvnw test
```

Integration tests start PostgreSQL in a container, so **Docker must be running**.

## Roadmap

- [x] Call lifecycle (`CallStatus`) with unit tests
- [x] `EmergencyCall` registration with unit tests
- [ ] `assignTo` / `start` / `close`, rejecting illegal transitions
- [ ] JPA entities + Flyway migrations (PostgreSQL), repository tests with Testcontainers
- [ ] REST API for registering, assigning and closing calls (DTOs, validation, proper status codes)
- [ ] Global error handling (`@RestControllerAdvice`): illegal transition → 409, unknown call → 404
- [ ] Optimistic locking (`@Version`), so two dispatchers cannot take the same call at once
- [ ] Docker Compose (app + PostgreSQL) and GitHub Actions CI running all tests
- [ ] OpenAPI / Swagger UI documentation
- [ ] Spring Security with roles (dispatcher, supervisor)
- [ ] Public deployment
