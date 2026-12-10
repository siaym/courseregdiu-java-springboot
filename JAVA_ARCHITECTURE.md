# JAVA ARCHITECTURE — CourseRegDIU

## 1. Layered Architecture
The Spring Boot backend (`backend/`) follows a clean 4-layer architecture:

1. **Controller Layer (`*/controller/`)**:
   - Receives HTTP requests, validates DTOs with `@Valid`, extracts the authenticated user via `SecurityUtils.requireCurrentUser()`, delegates to service interfaces, and returns `ResponseEntity<ApiResponse<T>>`.
   - Zero business logic in controllers.
2. **Service Layer (`*/service/`)**:
   - Implements business rules, ownership verification, duplicate application prevention, and state transitions.
   - Manages database transaction boundaries with `@Transactional`.
3. **Repository Layer (`*/repository/`)**:
   - Spring Data JPA interfaces using parameterized JPQL/method queries and pessimistic write locks (`LockModeType.PESSIMISTIC_WRITE`) for concurrent safety.
4. **Domain / Entity Layer (`*/entity/`, `enums/`, `interfaces/`)**:
   - JPA entities mapped directly to existing PostgreSQL tables (`profiles`, `courses`, `sections`, `semesters`, `registrations`, `registration_items`, `advisor_assignments`, `advisor_profiles`, `batch_semester_courses`, `payment_clearances`, `departments`) plus additive `user_credentials`.

---

## 2. Security Architecture
- **Stateless JWT**: `JwtTokenProvider` signs and validates HMAC-SHA256 tokens (`sub`, `email`, `role`).
- **Filter Chain**: `JwtAuthenticationFilter` validates `Authorization: Bearer <token>` on each request and populates `SecurityContextHolder`.
- **BCrypt**: `BCryptPasswordEncoder` hashes and verifies passwords.
- **Role-Based Access Control**:
  - `/api/auth/login`, `/api/auth/logout`, `/api/health` -> Public
  - `/api/student/**` -> `ROLE_STUDENT`
  - `/api/advisor/**` -> `ROLE_ADVISOR`
  - `/api/courses/**`, `/api/auth/me`, `/api/dashboard` -> Authenticated (`STUDENT` or `ADVISOR`)
- **Resource Ownership**:
  - Students can only view/withdraw their own `Registration` (`registration.isOwnedByStudent(studentId)`).
  - Advisors can only view/approve/reject applications of students assigned to them in `advisor_assignments` for that semester.
