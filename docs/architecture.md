# EduFlow — System Architecture

## 1. Overview

EduFlow is an AI-powered online learning platform developed using a microservices architecture.

The platform supports three main user roles:

- **Student:** Browses courses, enrolls in courses, studies lessons, completes quizzes, and tracks learning progress.
- **Instructor:** Creates and manages courses, modules, lessons, and assessments.
- **Administrator:** Manages users, approves instructor applications, and reviews courses before publication.

The system is organized into five business microservices and three infrastructure applications.

## 2. Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, TypeScript, Vite |
| Backend | Java, Spring Boot |
| API Gateway | Spring Cloud Gateway |
| Service Discovery | Netflix Eureka |
| Centralized Configuration | Spring Cloud Config |
| Authentication | Spring Security, JWT |
| Password Hashing | BCrypt |
| Databases | PostgreSQL |
| Database Migrations | Flyway |
| Object Storage | MinIO |
| AI Integration | Spring AI, Ollama |
| API Documentation | Springdoc OpenAPI |
| Monitoring | Spring Boot Actuator, OpenTelemetry, Jaeger |
| Containerization | Docker, Docker Compose |
| CI/CD | GitHub Actions |

## 3. High-Level Architecture

The frontend communicates with backend services through a single entry point: the API Gateway.

```mermaid
flowchart TB
    U[Students / Instructors / Admins]
    F[React Frontend]
    G[API Gateway]

    U --> F
    F --> G

    G --> AUTH[Auth Service]
    G --> COURSE[Course Service]
    G --> LEARN[Learning Service]
    G --> ASSESS[Assessment Service]
    G --> AI[AI Service]

    AUTH --> ADB[(Auth DB)]
    COURSE --> CDB[(Course DB)]
    COURSE --> MINIO[(MinIO Object Storage)]
    LEARN --> LDB[(Learning DB)]
    ASSESS --> ADB2[(Assessment DB)]

    LEARN -. Internal API .-> COURSE
    ASSESS -. Internal API .-> LEARN

    AI -. Internal API .-> COURSE
    AI -. Internal API .-> LEARN
    AI -. Internal API .-> ASSESS

    CS[Config Server] -. Configuration .-> AUTH
    CS -. Configuration .-> COURSE
    CS -. Configuration .-> LEARN
    CS -. Configuration .-> ASSESS
    CS -. Configuration .-> AI
    CS -. Configuration .-> G

    E[Eureka Server] -. Discovery .-> AUTH
    E -. Discovery .-> COURSE
    E -. Discovery .-> LEARN
    E -. Discovery .-> ASSESS
    E -. Discovery .-> AI
    E -. Discovery .-> G
```

## 4. Business Microservices

### 4.1 Auth Service

Responsible for authentication, user management, and authorization.

Responsibilities:

- Student registration.
- Instructor registration and application.
- User login and JWT generation.
- User profile management.
- Role-based access control.
- Instructor approval and rejection.
- User account status management.

Database: `auth_db`

Main domain entities:

- User
- Role
- UserRole
- InstructorProfile

### 4.2 Course Service

Responsible for course creation and content management.

Responsibilities:

- Course creation and editing.
- Module management.
- Lesson creation and editing.
- Lesson note management.
- Image and video uploads.
- Lesson media metadata management.
- Course submission and administrative approval.
- Course publication and archiving.

Database: `course_db`

Object storage: MinIO.

Main domain entities:

- Course
- Module
- Lesson
- LessonMedia

A lesson may contain:

- A text note stored in PostgreSQL.
- Multiple images stored in MinIO.
- Multiple videos stored in MinIO.

The database stores media metadata and object keys. The actual binary files are stored in MinIO.

The Course Service is responsible for managing uploads and providing authorized access to stored media.

### 4.3 Learning Service

Responsible for student enrollment and learning progress.

Responsibilities:

- Student enrollment in published courses.
- Enrollment management.
- Lesson progress tracking.
- Course completion calculations.
- Student learning dashboard.

Database: `learning_db`

Main domain entities:

- Enrollment
- LessonProgress

Enrollment is automatic. Once a student enrolls in a published course, the enrollment becomes active without instructor approval.

### 4.4 Assessment Service

Responsible for quizzes, attempts, and grading.

Responsibilities:

- Quiz creation and management.
- Question and answer-option management.
- Quiz publication.
- Quiz attempts.
- Automatic grading of multiple-choice questions.
- Attempt-limit enforcement.
- Quiz results and instructor reports.

Database: `assessment_db`

Main domain entities:

- Quiz
- Question
- QuestionOption
- QuizAttempt
- Answer

Instructors configure the maximum number of attempts allowed for each quiz.

### 4.5 AI Service

Responsible for AI-powered learning assistance.

Responsibilities:

- Answering student questions.
- Analyzing student learning progress.
- Reviewing quiz results.
- Providing learning recommendations.
- Identifying areas where students may need additional practice.

Technology: Spring AI and Ollama.

The AI Service uses internal APIs to retrieve relevant information from the Course, Learning, and Assessment Services.

AI conversations are stateless. Conversation history is not persisted.

The service uses the authenticated student's identity from the forwarded JWT when retrieving student-specific information.

The AI Service is supplementary. Its unavailability must not prevent students from accessing courses, lessons, or assessments.

## 5. Infrastructure Applications

### 5.1 API Gateway

The API Gateway is the single public entry point for backend requests.

Responsibilities:

- Routing requests to the appropriate microservice.
- JWT validation.
- Cross-Origin Resource Sharing (CORS) configuration.
- Centralized request handling.
- Request correlation.

Public API routes use the `/api/v1` prefix.

### 5.2 Eureka Server

Eureka provides service discovery.

Microservices register themselves with Eureka, allowing other services and the API Gateway to discover them without depending on hardcoded service addresses.

### 5.3 Config Server

Spring Cloud Config Server provides centralized configuration.

It retrieves application configuration from the separate Git-backed configuration repository.

Services obtain their configuration from Config Server rather than maintaining duplicated environment-specific configuration.

## 6. Data Management

Each business microservice owns its own PostgreSQL database.

| Service | Database |
|---|---|
| Auth Service | auth_db |
| Course Service | course_db |
| Learning Service | learning_db |
| Assessment Service | assessment_db |
| AI Service | No dedicated database in the initial implementation |

Services must not directly access another service's database.

Cross-service communication happens through APIs.

There are no cross-service database foreign keys. External identifiers are stored as UUID values.

Flyway manages database schema migrations. Hibernate uses `ddl-auto: validate` and does not modify the schema.

## 7. Media Storage

MinIO provides object storage for lesson images and videos.

The Course Service manages the storage operations.

Storage responsibilities:

- PostgreSQL stores lesson information and media metadata.
- MinIO stores the actual image and video files.
- Each media record references its object using an object key.
- Access to media is checked before a temporary download or access URL is generated.

MinIO runs locally through Docker Compose during development.

Persistent Docker volumes are used to retain uploaded media across container restarts and recreation.

## 8. Inter-Service Communication

Services communicate through HTTP-based APIs.

Examples:

| Calling Service | Target Service | Purpose |
|---|---|---|
| Learning | Course | Verify course publication and retrieve lessons |
| Assessment | Learning | Verify student enrollment |
| AI | Learning | Retrieve student progress |
| AI | Assessment | Retrieve quiz results |
| AI | Course | Retrieve course and lesson information |

Internal endpoints are not exposed as public Gateway routes.

The authenticated user's JWT is forwarded when a downstream service needs user-specific information.

Each service remains responsible for enforcing its own business rules and authorization.

## 9. Security Architecture

The platform uses Spring Security and JWT-based authentication.

Security principles:

- Passwords are hashed using BCrypt.
- JWTs carry the authenticated user's identity and authorities.
- The API Gateway validates incoming tokens.
- Downstream services enforce business-level authorization.
- Student identity is obtained from the authenticated principal, not trusted from request-body fields.
- Instructors can manage only their own courses.
- Administrative operations require the appropriate role.
- Media access is authorized before temporary access URLs are issued.
- Secrets and credentials are supplied through environment variables rather than committed to Git.

## 10. Error Handling and API Standards

The backend uses consistent REST API conventions.

- DTOs are used for request and response payloads.
- Jakarta Bean Validation validates incoming requests.
- `@RestControllerAdvice` provides centralized exception handling.
- Spring `ProblemDetail` provides standardized error responses.
- Pagination is used for collection endpoints.
- Database changes are managed through Flyway migrations.
- Transactions are maintained within individual services.

Common HTTP status codes:

| Status | Meaning |
|---|---|
| 200 | Successful request |
| 201 | Resource created |
| 204 | Successful request with no response body |
| 400 | Invalid request |
| 401 | Authentication required |
| 403 | Access forbidden |
| 404 | Resource not found |
| 409 | Resource conflict |
| 422 | Business rule violation |
| 500 | Internal server error |
| 503 | Dependent service unavailable |

## 11. Local Deployment Architecture

The application is developed and run locally using Docker Compose.

The local environment includes:

- Frontend.
- API Gateway.
- Eureka Server.
- Config Server.
- Five business microservices.
- PostgreSQL databases.
- MinIO.
- Ollama.
- Jaeger.

Only the frontend and API Gateway publish host ports in the final Docker Compose deployment. Other services and infrastructure components communicate over internal Docker networks.

Persistent Docker volumes are used for PostgreSQL and MinIO data.

## 12. Testing and Continuous Integration

GitHub Actions provides automated integration into the development workflow.

The CI pipeline will:

- Build the backend applications.
- Run automated tests.
- Generate and upload test reports.
- Cache Maven dependencies.
- Build Docker images on pushes to the main branch.

The project is tested incrementally as each service is implemented.