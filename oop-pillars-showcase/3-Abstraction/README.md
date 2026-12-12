# 3. Abstraction

## Concept
Exposing high-level behavioral contracts (interfaces) to callers while hiding complex business logic, database locking, and external API integrations inside concrete implementation classes.

## What Functionality It Performs in CourseRegDIU

### 1. Core Domain Interfaces (`interfaces/`)
- **Live path:** `backend/src/main/java/com/courseregdiu/interfaces/`
- **Files:**
  - `Authenticatable.java` — contract for login eligibility (`getEmail()`, `getRole()`, `isActiveForLogin()`).
  - `OwnableResource.java` — contract for ownership enforcement (`isOwnedByStudent(UUID)`, `isAccessibleByAdvisor(UUID)`).
  - `StatusTransitionable.java` — contract for validating registration status transitions (`validateTransition(ApplicationStatus, UserRole)`).
  - `DashboardProvider.java` — contract for role-specific dashboard generation.

### 2. Course Registration Engine Abstraction (`RegistrationService` -> `RegistrationServiceImpl`)
- **Live paths:**
  - `backend/src/main/java/com/courseregdiu/registration/service/RegistrationService.java`
  - `backend/src/main/java/com/courseregdiu/registration/service/RegistrationServiceImpl.java`
- **Site feature:** Student Course Registration (`/courses`), Application Tracking (`/student/tracking`), and Withdrawal.
- **How it works:**
  - Controllers call `RegistrationService.submitApplication(...)` without knowing any implementation details.
  - Inside `RegistrationServiceImpl`, `@Transactional` logic hides: `BatchSemesterCourse` eligibility checks, theory/lab `parentSection` pairing, schedule time-clash detection, `PESSIMISTIC_WRITE` row locking, Resend email notifications, and audit logging.

### 3. Authentication Abstraction (`AuthenticationService`)
- **Live path:** `backend/src/main/java/com/courseregdiu/auth/service/AuthenticationService.java`
- **Site feature:** Email/Password & Google Sign-In (`/login`).
- **How it works:** Hides BCrypt password verification, Google TokenInfo (`aud`, `iss`, `exp`, `email_verified`) validation, `@diu.edu.bd` / `authorized_emails` policy checks, and JWT cookie creation behind `login(...)` and `loginWithGoogle(...)`.
