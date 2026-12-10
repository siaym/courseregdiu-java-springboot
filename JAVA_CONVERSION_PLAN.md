# JAVA CONVERSION PLAN — CourseRegDIU

## 1. Architecture Overview
We will add a standalone Maven Spring Boot 3.x backend in `backend/` inside the repository root (`f:\oop project\courseregdiu\backend\`), keeping the Next.js frontend at the repository root (`src/`).

```
Next.js 16 Frontend (Port 3000)
   │  HTTP/JSON + Authorization: Bearer <JWT>
   ▼
Spring Boot 3.x REST API (Port 8080)
   ├── Security Filter Chain (CORS + JwtAuthenticationFilter + @PreAuthorize)
   ├── Controllers (DTO validation via @Valid, clean HTTP status codes)
   ├── Services (@Transactional business logic, OOP interfaces & polymorphism)
   ├── Repositories (Spring Data JPA, parameterized JPQL/SQL)
   └── Existing PostgreSQL Database (ddl-auto=validate/none)
```

---

## 2. Package Structure (`com.courseregdiu`)
- `CourseRegDiuApplication.java`
- `config/` — `SecurityConfig`, `CorsConfig`, `JpaConfig`, `DemoPasswordInitializer`
- `security/` — `JwtTokenProvider`, `JwtAuthenticationFilter`, `CustomUserDetailsService`, `AuthenticatedUser`
- `common/exception/` — `ResourceNotFoundException`, `InvalidCredentialsException`, `UnauthorizedAccessException`, `DuplicateApplicationException`, `InvalidApplicationStateException`, `BusinessValidationException`, `GlobalExceptionHandler` (`@RestControllerAdvice`)
- `common/response/` — `ApiResponse<T>`, `ErrorResponse`
- `enums/` — `UserRole`, `ApplicationStatus`, `CourseType`, `SemesterSeason`
- `interfaces/` — `Authenticatable`, `OwnableResource`, `StatusTransitionable`
- `user/` — `BaseUser` (mapped superclass / shared abstraction), `UserProfile` (`profiles` entity), `UserProfileRepository`
- `student/` — `StudentService`, `StudentServiceImpl`, `StudentController`, DTOs (`StudentDashboardResponse`, `StudentProfileResponse`, `UpdatePhoneRequest`)
- `advisor/` — `AdvisorProfile` (`advisor_profiles`), `AdvisorAssignment` (`advisor_assignments`), `AdvisorService`, `AdvisorServiceImpl`, `AdvisorController`, DTOs (`AdvisorDashboardResponse`, `AdvisorQueueResponse`, `AdvisorProfileResponse`)
- `course/` — `Course`, `Section`, `Semester`, `Department`, `BatchSemesterCourse`, repositories, `CourseService`, `CourseServiceImpl`, `CourseController`, DTOs
- `registration/` — `Registration`, `RegistrationItem`, repositories, `RegistrationService`, `RegistrationServiceImpl`, `ApplicationReviewService`, `ApplicationReviewServiceImpl`, `StudentRegistrationController`, `AdvisorReviewController`, DTOs
- `auth/` — `AuthenticationService`, `AuthenticationServiceImpl`, `AuthController`, DTOs (`LoginRequest`, `LoginResponse`, `UserMeResponse`)

---

## 3. REST API Contract

### Authentication (`/api/auth`)
- `POST /api/auth/login` — Validates email + BCrypt password, returns JWT + user profile + role.
- `POST /api/auth/logout` — Stateless acknowledgment (client clears JWT).
- `GET /api/auth/me` — Returns authenticated user's profile & role.

### Student (`/api/student`) — Requires `ROLE_STUDENT`
- `GET /api/student/dashboard` — Active semester, registration window, assigned advisor, current registration status, payment clearance.
- `GET /api/student/profile` — Student profile + department + academic metrics.
- `PATCH /api/student/profile/phone` — Updates student phone number.
- `GET /api/student/applications` — Lists student's registration applications (current & history).
- `GET /api/student/applications/{id}` — Fetches single application owned by student.
- `POST /api/student/applications` — Atomically submits/resubmits registration application (`PENDING_ADVISOR`).
- `PATCH /api/student/applications/{id}/withdraw` — Returns non-approved application to `DRAFT`.

### Advisor (`/api/advisor`) — Requires `ROLE_ADVISOR`
- `GET /api/advisor/dashboard` — Advisor summary counts + active semester + profile.
- `GET /api/advisor/applications?semesterId=...` — Returns `pending`, `approved`, `notApplied` queues strictly for assigned students.
- `GET /api/advisor/applications/{id}` — Returns full application details after verifying advisor assignment ownership.
- `PATCH /api/advisor/applications/{id}/approve` — Atomically approves `PENDING_ADVISOR` application.
- `PATCH /api/advisor/applications/{id}/reject` — Atomically rejects `PENDING_ADVISOR` application with optional `notes` (never deletes).
- `GET /api/advisor/students` — Lists assigned advisees.
- `GET /api/advisor/profile` — Advisor profile details.

### Courses & Semesters (`/api/courses`) — Authenticated
- `GET /api/courses` — Lists active courses (supports `?semesterId=...&batch=...&query=...&category=...`).
- `GET /api/courses/{id}` — Course details + active semester sections.
- `GET /api/courses/semesters` — Lists semesters (active first).

---

## 4. Frontend Integration Plan
1. Create `src/lib/api/client.ts` with centralized `NEXT_PUBLIC_API_BASE_URL` (default `http://localhost:8080`), JWT token storage (`localStorage` + `diu_jwt` cookie for client/server access), automatic `Authorization: Bearer <token>` header injection, and uniform error parsing.
2. Create `src/lib/api/auth.ts`, `src/lib/api/student.ts`, `src/lib/api/advisor.ts`, `src/lib/api/courses.ts`.
3. Update `LoginPageView` / `EmailSignInForm` to authenticate via `POST /api/auth/login` with email + password (removing Google OAuth dependency for the demo).
4. Update Student and Advisor views/pages to fetch data from and submit mutations to the Spring Boot REST API while preserving all existing UI components, styling, and layouts.
