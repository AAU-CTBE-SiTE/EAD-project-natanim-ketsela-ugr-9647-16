# EduFlow

**AI-Powered Online Learning Platform**

EduFlow is a microservices-based online learning platform that connects students and instructors.

## Core Features

- User registration, authentication, and role-based access.
- Instructor applications and approval.
- Course creation and publishing.
- Lessons containing text notes, images, and videos.
- Student course enrollment and learning progress tracking.
- Quizzes, assessments, and results.
- AI-powered learning assistance and personalized feedback.

## Technology Stack

- **Frontend:** React, TypeScript, Vite
- **Backend:** Java, Spring Boot
- **Microservices Infrastructure:** Spring Cloud Gateway, Eureka, Config Server
- **Database:** PostgreSQL
- **Database Migrations:** Flyway
- **Object Storage:** MinIO
- **AI:** Spring AI, Ollama
- **Containerization:** Docker, Docker Compose
- **Monitoring:** Spring Boot Actuator, OpenTelemetry, Jaeger

## Architecture

EduFlow consists of five business microservices:

1. Auth Service
2. Course Service
3. Learning Service
4. Assessment Service
5. AI Service

Infrastructure applications include API Gateway, Eureka Server, and Config Server.