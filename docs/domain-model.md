# EduFlow — Domain Model

## 1. Overview

The EduFlow domain model is divided among five business microservices.

Each service owns its domain entities and database. Services communicate through APIs rather than accessing one another's databases.

All primary identifiers use UUIDs. Timestamps are stored in UTC using `Instant`.

---

## 2. Auth Service

Database: `auth_db`

### 2.1 User

Represents a registered platform user.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| email | String | Unique email address |
| passwordHash | String | BCrypt password hash |
| fullName | String | User's full name |
| enabled | Boolean | Whether the account is active |
| createdAt | Instant | Registration timestamp |

### 2.2 Role

Represents an authorization role available in the platform.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| name | Enum | ADMIN, STUDENT, INSTRUCTOR |

Role names are predefined by the application.

### 2.3 UserRole

Associates users with their assigned roles.

| Field | Type | Description |
|---|---|---|
| userId | UUID | Foreign key to User |
| roleId | UUID | Foreign key to Role |

The combination of `userId` and `roleId` must be unique.

A user may have multiple roles.


### 2.4 InstructorProfile

Represents a user's application to become an instructor.

| Attribute | Type | Description |
|---|---|---|
| userId | UUID | Primary key; references User |
| bio | TEXT | Applicant's professional introduction |
| areasOfExpertise | TEXT | Subjects the applicant intends to teach |
| approvalStatus | ApprovalStatus | Current application status |
| submittedAt | TIMESTAMPTZ | Most recent submission date |
| reviewedAt | TIMESTAMPTZ | Date of the latest administrative review |
| reviewedBy | UUID | Administrator who reviewed the application |
| rejectionReason | TEXT | Explanation provided when rejected |

**ApprovalStatus enum:**
- DRAFT
- PENDING
- APPROVED
- REJECTED

### 2.5 InstructorDocument

Stores metadata for an instructor applicant's supporting documents. Actual PDF files are stored in MinIO.

| Attribute | Type | Description |
|---|---|---|
| id | UUID | Primary key |
| instructorUserId | UUID | References InstructorProfile.userId |
| documentType | DocumentType | Type of supporting document |
| objectKey | VARCHAR(500) | Object identifier in MinIO |
| originalFilename | VARCHAR(255) | Original uploaded filename |
| contentType | VARCHAR(100) | Must be application/pdf |
| fileSize | BIGINT | File size in bytes |
| uploadedAt | TIMESTAMPTZ | Upload timestamp |

**DocumentType enum:**
- ACADEMIC_TRANSCRIPT
- CV
- LETTER_OF_INTEREST

**Constraints:**
- One current document per document type per applicant.
- Each document must be a PDF.
- Maximum file size: 10 MB per document.
- Actual files are stored privately in MinIO; PostgreSQL stores only their metadata and object keys.


### Instructor Application Rules

1. A user can create an instructor application and save it as a draft.
2. An application must include all three supporting documents before submission:
   - Most recent academic transcript relevant to the intended teaching area.
   - CV.
   - Letter of Interest.
3. Applicants can edit their profile and replace documents while the application is in DRAFT status.
4. Once submitted, the application enters PENDING status and awaits administrator review.
5. Administrators can approve or reject pending applications.
6. Approval grants the user the INSTRUCTOR role.
7. Rejection must include a reason explaining the decision.
8. Rejected applicants can edit their application and resubmit it.
9. Resubmission updates submittedAt and clears the previous review information.
10. Approved applications cannot be resubmitted through this workflow.
11. The application stores the latest submission and review information; historical application versions are not maintained.
12. Instructor documents must remain private and accessible only through authorized application endpoints.


## 3. Course Service

Database: `course_db`

### 3.1 Course

Represents a course created by an instructor.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| instructorId | UUID | External Auth Service user identifier |
| title | String | Course title |
| description | Text | Course description |
| category | String | Course category |
| level | Enum | BEGINNER, INTERMEDIATE, ADVANCED |
| status | Enum | Course publication status |
| createdAt | Instant | Creation timestamp |
| updatedAt | Instant | Last modification timestamp |

Course statuses:

- DRAFT
- PENDING_APPROVAL
- APPROVED
- REJECTED
- PUBLISHED
- ARCHIVED

An instructor can edit their own courses.

An administrator reviews submitted courses.

A course must contain at least one module and one lesson before publication.

### 3.2 Module

Represents a section within a course.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| courseId | UUID | Foreign key to Course |
| title | String | Module title |
| position | Integer | Display order |

A course contains multiple modules.

### 3.3 Lesson

Represents an individual learning unit within a module.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| moduleId | UUID | Foreign key to Module |
| title | String | Lesson title |
| note | Text | Optional textual lesson content |
| position | Integer | Display order |
| estimatedMinutes | Integer | Estimated completion time |

A lesson belongs to one module.

A lesson may contain a text note, multiple images, and multiple videos.

### 3.4 LessonMedia

Stores metadata about images and videos associated with a lesson.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| lessonId | UUID | Foreign key to Lesson |
| mediaType | Enum | IMAGE, VIDEO |
| objectKey | String | MinIO object identifier |
| originalFilename | String | Original uploaded filename |
| contentType | String | MIME type |
| fileSize | Long | File size in bytes |
| position | Integer | Display order |
| createdAt | Instant | Upload timestamp |

The actual binary files are stored in MinIO.

The database stores only their metadata and object keys.

---

## 4. Learning Service

Database: `learning_db`

### 4.1 Enrollment

Represents a student's enrollment in a course.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| studentId | UUID | External Auth Service user identifier |
| courseId | UUID | External Course Service identifier |
| status | Enum | ACTIVE, COMPLETED, DROPPED |
| enrolledAt | Instant | Enrollment timestamp |
| completedAt | Instant | Completion timestamp |

The combination of `studentId` and `courseId` must be unique.

A student can enroll immediately in a published course.

### 4.2 LessonProgress

Tracks an individual student's progress through a lesson.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| enrollmentId | UUID | Foreign key to Enrollment |
| lessonId | UUID | External Course Service identifier |
| status | Enum | NOT_STARTED, IN_PROGRESS, COMPLETED |
| startedAt | Instant | First start timestamp |
| completedAt | Instant | Completion timestamp |

The combination of `enrollmentId` and `lessonId` must be unique.

Course progress percentage:

`(Completed lessons / Total lessons) × 100`

A course is completed when all its required lessons are completed.

---

## 5. Assessment Service

Database: `assessment_db`

### 5.1 Quiz

Represents an assessment associated with a course.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| courseId | UUID | External Course Service identifier |
| lessonId | UUID (nullable) | lesson identifier|
| title | String | Quiz title |
| passingScore | Decimal | Minimum percentage required to pass |
| maxAttempts | Integer | Maximum permitted attempts |
| status | Enum | DRAFT, PUBLISHED, ARCHIVED |

### 5.2 Question

Represents an individual quiz question.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| quizId | UUID | Foreign key to Quiz |
| questionText | Text | Question content |
| points | Decimal | Points awarded for a correct answer |

### 5.3 QuestionOption

Represents an available answer option.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| questionId | UUID | Foreign key to Question |
| optionText | String | Option content |
| correct | Boolean | Whether the option is correct |

Correct-answer information must never be exposed in student-facing quiz responses.

### 5.4 QuizAttempt

Represents one student's attempt at a quiz.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| quizId | UUID | External Quiz identifier |
| studentId | UUID | External Auth Service user identifier |
| attemptNumber | Integer | Sequential attempt number |
| score | Decimal | Achieved score |
| passed | Boolean | Whether the student passed |
| status | Enum | IN_PROGRESS, SUBMITTED, GRADED, EXPIRED |
| startedAt | Instant | Attempt start timestamp |
| submittedAt | Instant | Submission timestamp |

The maximum attempt count is enforced by the Assessment Service.

### 5.5 Answer

Stores the answer selected by a student.

| Field | Type | Description |
|---|---|---|
| id | UUID | Primary identifier |
| attemptId | UUID | Foreign key to QuizAttempt |
| questionId | UUID | External Question identifier |
| selectedOptionId | UUID | External QuestionOption identifier |
| correct | Boolean | Whether the selected answer was correct |

---

## 6. AI Service

The initial AI Service does not maintain a separate business database.

It retrieves information from other services through internal APIs.

Examples of retrieved information:

- Student enrollments.
- Course details and lesson content.
- Lesson completion status.
- Quiz results.
- Assessment performance.

The AI Service does not own or modify these records.

AI conversations are stateless and are not persisted.

---

## 7. Entity Relationships

### Auth Service

- User and Role have a many-to-many relationship through UserRole.
- User has an optional InstructorProfile.
- A user can have multiple roles.
- InstructorProfile has many InstructorDocument records (up to three).

### Course Service

- Course has many Modules.
- Module has many Lessons.
- Lesson has many LessonMedia records.

### Learning Service

- Enrollment belongs to one student and one course.
- Enrollment has many LessonProgress records.
- LessonProgress references a lesson owned by Course Service.

### Assessment Service

- Quiz has many Questions.
- Question has many QuestionOptions.
- QuizAttempt belongs to one quiz and one student.
- QuizAttempt has many Answers.

---

## 8. Data Ownership and Integrity

Each service is responsible for validating and maintaining its own data.

| Relationship | Integrity mechanism |
|---|---|
| Course → Module | Database foreign key |
| Module → Lesson | Database foreign key |
| Lesson → LessonMedia | Database foreign key |
| User → UserRole | Database foreign key |
| UserRole → Role | Database foreign key |
| Enrollment → LessonProgress | Database foreign key |
| Quiz → Question | Database foreign key |
| Question → QuestionOption | Database foreign key |
| QuizAttempt → Answer | Database foreign key |
| Enrollment → Course | Internal API validation |
| LessonProgress → Lesson | Internal API validation |
| QuizAttempt → Student | Authenticated identity and API validation |

No database foreign keys cross service boundaries.

Unique constraints and indexes enforce important business invariants.

Flyway manages schema creation and changes. Hibernate validates the resulting schema without modifying it.