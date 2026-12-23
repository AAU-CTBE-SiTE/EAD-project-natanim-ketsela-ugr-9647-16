# API Contracts

## 1. API Conventions and Standards

### 1.1 API Versioning

All public APIs are exposed through the API Gateway and use the `/api/v1` prefix.

Example:

`GET /api/v1/courses`

This allows future API versions to be introduced without immediately breaking existing clients.

### 1.2 Base URL

During local development, the frontend communicates with the API Gateway:

`http://localhost:8081`

Individual microservices are not accessed directly by the frontend.

### 1.3 HTTP Methods

| Method | Purpose |
|---|---|
| GET | Retrieve resources |
| POST | Create resources or trigger actions |
| PUT | Replace or update an existing resource |
| PATCH | Partially update a resource or change its state |
| DELETE | Delete or archive a resource, depending on the operation |

### 1.4 Authentication

Protected endpoints require a JWT access token in the Authorization header.

`Authorization: Bearer <access-token>`

Public endpoints do not require authentication.

Each service enforces authorization based on the authenticated user's identity and roles. User identity must be obtained from the validated JWT rather than trusted request-body fields.

### 1.5 Data Formats

- Request and response bodies use JSON unless an endpoint explicitly requires multipart form data.
- Resource identifiers use UUIDs.
- Timestamps use ISO 8601 format in UTC.
- Monetary values are not required in the current project scope.

Example timestamp:

`2026-12-23T15:30:00Z`

### 1.6 Pagination

Collection endpoints that may return large result sets support pagination.

Query parameters:

- `page`: zero-based page number.
- `size`: number of records per page.

Example:

`GET /api/v1/courses?page=0&size=10`

Paginated responses follow this structure:

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 45,
  "totalPages": 5,
  "last": false
}
```

### 1.7 Standard HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 OK | Request completed successfully |
| 201 Created | Resource created successfully |
| 204 No Content | Request succeeded without a response body |
| 400 Bad Request | Invalid request data |
| 401 Unauthorized | Authentication is missing or invalid |
| 403 Forbidden | User does not have permission |
| 404 Not Found | Requested resource does not exist |
| 409 Conflict | Request conflicts with the current resource state |
| 422 Unprocessable Entity | Request violates a business rule |
| 500 Internal Server Error | Unexpected server error |
| 503 Service Unavailable | Required downstream service is unavailable |

### 1.8 Error Response Format

Services use Spring's `ProblemDetail` response format for consistent error handling.

Example:

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "The course has already been published.",
  "instance": "/api/v1/courses/123/publish"
}
```

### 1.9 API Documentation

Each microservice exposes its own OpenAPI documentation through Springdoc. The API Gateway provides the single public entry point for frontend requests.
## 2. Authentication and User Management

All authentication and user-management endpoints are handled by the Auth Service.

Base path: `/api/v1/auth`

### 2.1 Student Registration

**Endpoint:** `POST /api/v1/auth/register/student`

**Access:** Public

**Request:**

```json
{
  "fullName": "John Doe",
  "email": "john@example.com",
  "password": "SecurePassword123"
}
```

**Success response:** `201 Created`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "fullName": "John Doe",
  "email": "john@example.com",
  "roles": ["STUDENT"]
}
```

The password is securely hashed and never returned in API responses.

### 2.2 Instructor Application

**Endpoint:** `POST /api/v1/auth/register/instructor`

**Access:** Public

**Request:**

```json
{
  "fullName": "Jane Doe",
  "email": "jane@example.com",
  "password": "SecurePassword123",
  "bio": "Experienced software engineering instructor."
}
```

**Success response:** `201 Created`

```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440001",
  "fullName": "Jane Doe",
  "email": "jane@example.com",
  "approvalStatus": "PENDING"
}
```

The application creates a user account and an instructor profile with a pending approval status. The `INSTRUCTOR` role is granted only after admin approval.

### 2.3 Login

**Endpoint:** `POST /api/v1/auth/login`

**Access:** Public

**Request:**

```json
{
  "email": "john@example.com",
  "password": "SecurePassword123"
}
```

**Success response:** `200 OK`

```json
{
  "accessToken": "<jwt-access-token>",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "fullName": "John Doe",
    "email": "john@example.com",
    "roles": ["STUDENT"]
  }
}
```

The Auth Service validates the credentials and issues a signed JWT containing the user's identity and assigned roles.

### 2.4 Get Current User

**Endpoint:** `GET /api/v1/auth/me`

**Access:** Authenticated users

**Success response:** `200 OK`

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "fullName": "John Doe",
  "email": "john@example.com",
  "roles": ["STUDENT"],
  "enabled": true
}
```

The user's identity is obtained from the JWT, not from request parameters.

### 2.5 Get All Users

**Endpoint:** `GET /api/v1/auth/admin/users`

**Access:** ADMIN

**Query parameters:**

- `page`
- `size`
- `role` (optional)
- `enabled` (optional)

**Success response:** `200 OK`

Returns a paginated list of user profiles. Password hashes are never exposed.

### 2.6 Update User Status

**Endpoint:** `PATCH /api/v1/auth/admin/users/{userId}/status`

**Access:** ADMIN

**Request:**

```json
{
  "enabled": false
}
```

**Success response:** `200 OK`

Returns the updated user profile.

Disabled users cannot authenticate or access protected resources.

### 2.7 Get Pending Instructor Applications

**Endpoint:** `GET /api/v1/auth/admin/instructors/pending`

**Access:** ADMIN

**Success response:** `200 OK`

Returns a paginated list of instructor applications awaiting review.

### 2.8 Approve Instructor Application

**Endpoint:** `PATCH /api/v1/auth/admin/instructors/{userId}/approve`

**Access:** ADMIN

**Success response:** `200 OK`

```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440001",
  "approvalStatus": "APPROVED",
  "roles": ["STUDENT", "INSTRUCTOR"]
}
```

The Auth Service updates the instructor profile's approval status and assigns the `INSTRUCTOR` role.

### 2.9 Reject Instructor Application

**Endpoint:** `PATCH /api/v1/auth/admin/instructors/{userId}/reject`

**Access:** ADMIN

**Request:**

```json
{
  "reason": "Insufficient teaching experience."
}
```

**Success response:** `200 OK`

```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440001",
  "approvalStatus": "REJECTED",
  "reason": "Insufficient teaching experience."
}
```

The instructor profile is marked as rejected, and the user does not receive the `INSTRUCTOR` role.