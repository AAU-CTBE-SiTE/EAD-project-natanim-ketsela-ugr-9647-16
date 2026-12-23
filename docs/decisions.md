# Architecture Decision Records (ADRs)

This document records the major architectural and technical decisions made during the design of EduFlow.

## ADR-001: Adopt a Microservices Architecture

**Status:** Accepted

### Context

EduFlow contains several distinct business capabilities, including authentication, course management, learning progress tracking, assessments, and AI assistance.

Combining all these capabilities into one application could make the system harder to maintain as its responsibilities grow.

### Decision

Adopt a microservices architecture with five independent business services:

- Auth Service
- Course Service
- Learning Service
- Assessment Service
- AI Service

Each service owns its business logic and data.

### Rationale

- Separates the system into clearly defined business responsibilities.
- Allows services to be developed, tested, and deployed independently.
- Makes it easier to maintain and modify individual capabilities.
- Reduces direct dependencies between business modules.

### Consequences

**Benefits:**
- Clear separation of responsibilities.
- Independent service deployment.
- Easier isolation of service-specific failures.

**Trade-offs:**
- Requires service discovery and centralized configuration.
- Introduces network communication and distributed failure handling.
- Requires additional infrastructure and monitoring.
- Makes local development more complex than a monolithic application.

## ADR-002: Database Per Service

**Status:** Accepted

### Context

Multiple business services need to store and manage different types of data.

Sharing one database across all services would create tight coupling between their data models.

### Decision

Each business service owns a separate PostgreSQL database:

| Service | Database |
|---|---|
| Auth Service | auth_db |
| Course Service | course_db |
| Learning Service | learning_db |
| Assessment Service | assessment_db |
| AI Service | No dedicated database initially |

A service can access its own database directly but must use another service's API to access data owned by that service.

### Rationale

- Preserves data ownership.
- Prevents services from directly depending on another service's database schema.
- Allows each service to evolve its database independently.
- Reduces coupling between business services.

### Consequences

**Benefits:**
- Independent database schema management.
- Clear ownership of business data.
- Reduced database-level coupling.

**Trade-offs:**
- Cross-service queries require API communication.
- Maintaining consistency across services requires additional coordination.
- More database instances or databases must be managed.

## ADR-003: JWT-Based Authentication

**Status:** Accepted

### Context

EduFlow has three user roles: STUDENT, INSTRUCTOR, and ADMIN. Users need to authenticate and access resources according to their assigned roles.

### Decision

Use Spring Security with JSON Web Tokens (JWT) for authentication and authorization.

The Auth Service authenticates users and issues signed access tokens. Other services validate the token and enforce their own authorization rules.

### Rationale

- Supports stateless authentication.
- Allows multiple services to authenticate requests without maintaining shared server-side sessions.
- Provides user identity and role information to downstream services.
- Integrates with Spring Security.

### Consequences

**Benefits:**
- Centralized credential validation.
- No shared HTTP session storage required.
- Suitable for communication through the API Gateway.

**Trade-offs:**
- Tokens require secure signing-key management.
- Role changes may not immediately affect already-issued tokens.
- Token expiration and renewal must be handled.

## ADR-004: MinIO for Media Object Storage

**Status:** Accepted

### Context

Lessons may contain multiple images and videos. Storing large binary files directly in PostgreSQL would increase database storage and backup overhead.

### Decision

Use MinIO as object storage for lesson images and videos.

PostgreSQL stores media metadata and object keys, while the actual binary files are stored in MinIO.

MinIO runs locally through Docker Compose with persistent storage.

### Rationale

- Separates media storage from relational business data.
- Supports object-based storage for images and videos.
- Provides an S3-compatible API.
- Can be integrated with Spring Boot applications.

### Consequences

**Benefits:**
- Keeps large media files outside PostgreSQL.
- Supports multiple media files per lesson.
- Persistent volumes preserve uploaded files across container restarts.

**Trade-offs:**
- Introduces another infrastructure component.
- Requires access control for uploaded and downloaded media.
- Media storage must be backed up separately from PostgreSQL.

## ADR-005: Synchronous REST Communication

**Status:** Accepted

### Context

Business services need to exchange information. For example, Learning Service must verify that a course is published before enrolling a student.

### Decision

Use synchronous HTTP REST communication between microservices for the initial implementation.

Services communicate through their internal APIs using service discovery and appropriate HTTP clients.

### Rationale

- Simple to implement and understand.
- Suitable for request-response operations.
- Makes service interactions straightforward to demonstrate during the technical defense.
- Avoids introducing message brokers and additional infrastructure.

### Consequences

**Benefits:**
- Direct request-response communication.
- Easier debugging of service interactions.
- Fewer infrastructure components.

**Trade-offs:**
- A service may become unavailable when a required downstream service is unavailable.
- Network latency affects request processing.
- Timeouts and error handling are necessary.

## ADR-006: Stateless AI Assistant Using Ollama

**Status:** Accepted

### Context

Students need an AI assistant that can answer questions using information about their enrolled courses, learning progress, and quiz results.

### Decision

Use Spring AI with Ollama to provide AI-powered assistance.

The AI Service retrieves relevant user-scoped information from Course, Learning, and Assessment Services through internal APIs.

The service does not persist conversation history.

### Rationale

- Allows answers to use actual platform data.
- Keeps the AI service independent from the main learning workflows.
- Supports local model execution through Ollama.
- Avoids storing additional conversation data.

### Consequences

**Benefits:**
- Context-aware educational assistance.
- No conversation-history database required.
- Core learning functionality remains independent of AI availability.

**Trade-offs:**
- AI responses depend on the availability of Ollama and the required services.
- Model performance depends on available hardware and the selected model.
- The service must carefully enforce user-scoped data access.

## ADR-007: Flyway for Database Schema Management

**Status:** Accepted

### Context

Each service owns its database schema. Database changes need to be version-controlled and applied consistently across development and deployment environments.

### Decision

Use Flyway for database schema migrations.

Hibernate is configured with `ddl-auto: validate` so that it checks entity mappings against the existing schema without automatically modifying database tables.

### Rationale

- Keeps schema changes explicit and version-controlled.
- Provides an ordered migration history.
- Prevents Hibernate from unexpectedly modifying database structures.
- Supports consistent database initialization.

### Consequences

**Benefits:**
- Reproducible database schemas.
- Clear history of database changes.
- Better control over schema evolution.

**Trade-offs:**
- Developers must create migration scripts when changing the schema.
- Migration scripts must be maintained carefully.

## ADR-008: Docker Compose for Local Deployment

**Status:** Accepted

### Context

EduFlow contains multiple Spring Boot services, a React frontend, PostgreSQL databases, MinIO, Ollama, and infrastructure services.

Running and configuring each component manually would make local development unnecessarily complicated.

### Decision

Use Docker Compose to manage the local development environment.

Services, databases, and infrastructure components are defined in a centralized Compose configuration.

### Rationale

- Provides a consistent local environment.
- Simplifies startup and shutdown.
- Defines service dependencies and internal networking.
- Makes the project easier to demonstrate.

### Consequences

**Benefits:**
- One-command environment startup.
- Consistent service configuration.
- Easier local integration testing.

**Trade-offs:**
- Requires Docker and sufficient system resources.
- Container networking and persistent volumes need proper configuration.
- The Compose configuration must be maintained as the system grows.