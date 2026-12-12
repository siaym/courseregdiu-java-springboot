# 4. Polymorphism

## Concept
Treating different concrete classes uniformly through a shared interface or parent class reference, where the JVM executes the specific implementation/overridden method at runtime (dynamic dispatch).

## What Functionality It Performs in CourseRegDIU

### 1. Interface-Based Polymorphism — Role-Based Dashboard Dispatch
- **Live paths:**
  - `backend/src/main/java/com/courseregdiu/interfaces/DashboardProvider.java`
  - `backend/src/main/java/com/courseregdiu/common/response/HealthAndDashboardController.java`
  - `backend/src/main/java/com/courseregdiu/student/service/StudentServiceImpl.java`
  - `backend/src/main/java/com/courseregdiu/advisor/service/AdvisorServiceImpl.java`
- **Site feature:** Unified `GET /api/dashboard` endpoint serving both Student and Advisor portals.
- **How it works:**
  - Both `StudentServiceImpl` and `AdvisorServiceImpl` implement `DashboardProvider` (`supports(UserRole)` and `buildDashboard(UUID)`).
  - `HealthAndDashboardController` injects `List<DashboardProvider>` and selects the matching provider at runtime without hardcoded `if/else` chains per service.

### 2. Method Overriding — Live Account Status & Revocation Check
- **Live paths:**
  - `backend/src/main/java/com/courseregdiu/user/entity/BaseUser.java`
  - `backend/src/main/java/com/courseregdiu/student/entity/Student.java`
  - `backend/src/main/java/com/courseregdiu/admin/entity/Admin.java`
  - `backend/src/main/java/com/courseregdiu/security/JwtAuthenticationFilter.java`
- **Site feature:** Securing every protected request and immediately blocking deactivated users.
- **How it works:**
  - `BaseUser.isActiveForLogin()` is overridden in `Student` and `Admin` (e.g., checking `active` status).
  - `JwtAuthenticationFilter` loads `BaseUser` from the database on every request and calls `user.isActiveForLogin()` polymorphically to reject deactivated accounts even if they hold an unexpired JWT.

### 3. Interface Implementation on Domain Aggregates (`Registration.java`)
- **Live path:** `backend/src/main/java/com/courseregdiu/registration/entity/Registration.java`
- **Site feature:** Cross-student (`403`) & cross-advisor (`403`) access protection and valid status transitions.
- **How it works:** `Registration` implements `OwnableResource` (`isOwnedByStudent`, `isAccessibleByAdvisor`) and `StatusTransitionable` (`validateTransition`).
