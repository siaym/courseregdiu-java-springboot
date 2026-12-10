# CourseRegDIU — Complete Java 21 & Spring Boot Backend Conversion Report

## 1. Executive Summary

The **CourseRegDIU** backend has been fully rebuilt in **Java 21 + Spring Boot 3.4.3** (`backend/`) with an **independent PostgreSQL relational schema**, and the existing **Next.js 16 + React + TypeScript + Tailwind CSS** frontend (`src/`) has been connected exclusively to the Spring Boot REST API.

This conversion covers the **complete original CourseRegDIU feature set**, including:
- **Authentication & Authorization**: Email/password login (`BCrypt` + JWT), Google OAuth token/credential login (`/api/auth/google`), DIU email restriction enforcement, authorized personal email exceptions, and `STUDENT`, `ADVISOR`, and `ADMIN` role-based access control.
- **Student Workflows**: Onboarding (`/api/student/onboarding`), dashboard, profile & phone updates, course/semester/section browsing, registration submission (general & retake courses, previous/desired sections, payment clearance validation), status tracking, and withdrawal.
- **Advisor Workflows**: Dashboard, pending review queue, individual application review, approval/rejection with remarks, section management, assigned student roster, and advisor profile updates.
- **Complete Admin Panel (All 12 `/admin/*` pages)**:
  - `/admin` — System overview & statistics
  - `/admin/advisors` — Advisor management & rule preview/creation
  - `/admin/assignments` — Student-advisor assignment rules, ID range parsing (`StudentIdRangeParser`), and reassignment
  - `/admin/audit` — Audit log viewer (`AuditLogService`)
  - `/admin/batches` — Batch management & batch-semester-course studio
  - `/admin/curriculum` — Course catalog management & Excel workbook import
  - `/admin/emails` — Authorized personal email exceptions management
  - `/admin/import` — Advisor roster Excel workbook import wizard
  - `/admin/payments` — Payment clearance management
  - `/admin/registrations` — System-wide registration inspection & management
  - `/admin/semesters` — Semester lifecycle management
  - `/admin/settings` — System configuration & authentication settings (`/api/settings/public`, `/api/admin/settings`)
- **Notifications**: Resend email API integration with local mock fallback (`EmailNotificationService`).
- **Original Supabase Isolation**: The original `supabase/` directory and Supabase database were **never modified, migrated, or connected** by the Java backend.

---

## 2. Final Architecture

```text
Existing Next.js 16 Frontend (src/)
  React · TypeScript · Tailwind CSS · Existing UI Components
        │
        │  REST API / JSON (Bearer JWT + httpOnly session cookie)
        ▼
Java 21 + Spring Boot 3.4.3 Backend (backend/)
  ├── Security: Spring Security + JwtAuthenticationFilter + JwtTokenProvider
  ├── Controllers: AuthController, StudentController, AdvisorController,
  │                CourseController, SettingsController, AdminController
  ├── Services: AuthServiceImpl, StudentServiceImpl, AdvisorServiceImpl,
  │             RegistrationServiceImpl, CourseServiceImpl, AdminServiceImpl,
  │             AuditLogService, EmailNotificationService, StudentIdRangeParser
  └── Persistence: Spring Data JPA + Hibernate
        │
        ▼
Independent PostgreSQL 16 Database
  Docker (backend/docker-compose.yml) · pgAdmin 4 · Railway-ready
```

---

## 3. Database & Domain Model (`backend/`)

The independent relational schema uses `JOINED` inheritance for users and normalized domain tables:
- **Users & Roles**: `users` (`BaseUser`), `students` (`Student`), `advisors` (`Advisor`), `admins` (`Admin`)
- **Academic Structure**: `departments` (`Department`), `batches` (`Batch`), `semesters` (`Semester`), `courses` (`Course`), `sections` (`Section`), `batch_semester_courses` (`BatchSemesterCourse`)
- **Registration & Clearance**: `registrations` (`Registration`), `registration_items` (`RegistrationItem`), `payment_clearances` (`PaymentClearance`)
- **Administration & Governance**: `advisor_assignment_rules` (`AdvisorAssignmentRule`), `authorized_emails` (`AuthorizedEmail`), `audit_logs` (`AuditLog`), `system_settings` (`SystemSetting`)

Demo data is seeded on startup in local/dev profiles via `DemoPasswordInitializer` (default demo password: `DiuDemo@2026`, including `admin@diu.edu.bd`, 2 advisors, 3 students, 2 departments, 2 batches, 2 semesters, 5 courses, 5 sections, assignment rules, payment clearances, system settings, and an authorized personal email).

---

## 4. OOP Concepts Demonstrated

- **Encapsulation**: Domain entities use private fields, guarded state transitions (e.g., `Registration.approve()`, `Registration.reject()`, `Registration.withdraw()`), and DTO separation so JPA entities and password hashes are never exposed in API responses.
- **Abstraction**: Service interfaces (`AuthenticationService`, `RegistrationService`, `ApplicationReviewService`, `StudentService`, `AdvisorService`, `CourseService`, `AdminService`) decouple REST controllers from implementation details.
- **Inheritance**: `BaseUser` (`@Inheritance(strategy = InheritanceType.JOINED)`) is extended by `Student`, `Advisor`, and `Admin`, sharing identity/credential fields while specializing role attributes.
- **Polymorphism**: Role-specific behavior across `BaseUser` subclasses and service interface implementations injected via Spring DI.
- **Composition**: Services compose repositories, `AuditLogService`, `EmailNotificationService`, `StudentIdRangeParser`, and `PasswordEncoder`; `Registration` composes `RegistrationItem` entities.
- **Exception Handling & Transactions**: Custom domain exceptions (`ResourceNotFoundException`, `InvalidCredentialsException`, `UnauthorizedAccessException`, `DuplicateApplicationException`, `InvalidApplicationStateException`) handled centrally by `@RestControllerAdvice`, with `@Transactional` on registration submission, approval, rejection, withdrawal, and admin mutations.

---

## 5. Verification Results

### Backend (`backend/`)
- Command: `.\mvnw.cmd clean package`
- Result: `BUILD SUCCESS` — 109 main Java source files compiled, **5/5 tests passed**:
  - `CourseRegDiuIntegrationTest` (4/4 tests, including `adminEndpoints_googleAuth_andOnboarding_workEndToEnd`)
  - `RegistrationDomainUnitTest` (1/1 test)
- Packaged artifact: `backend/target/courseregdiu-backend-1.0.0.jar`

### Frontend (`courseregdiu/`)
- Command: `npm run build`
- Result: Exit code `0` — Next.js 16.4.6 (Turbopack) production build and TypeScript typecheck succeeded across all 34 routes (including all `/admin/*`, `/advisor/*`, `/student/*`, `/login`, `/onboarding`, `/registration`, `/courses`, `/schedule`, and `/dashboard` pages).

---

## 6. How to Run

### 1. Start Independent PostgreSQL (Docker)
```powershell
cd "f:\oop project\courseregdiu\backend"
docker compose up -d
```

### 2. Start Java Spring Boot Backend
```powershell
cd "f:\oop project\courseregdiu\backend"
.\mvnw.cmd spring-boot:run
```
Backend runs on `http://localhost:8080`.

### 3. Start Next.js Frontend
```powershell
cd "f:\oop project\courseregdiu"
npm run dev
```
Frontend runs on `http://localhost:3000`.
