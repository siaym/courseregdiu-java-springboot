# 2. Inheritance

## Concept
Defining shared attributes and behavior in a parent (super) class and specializing them in child (sub) classes using `extends`, avoiding code duplication and modeling real `"is-a"` relationships.

## What Functionality It Performs in CourseRegDIU

### 1. University User Role Hierarchy (`BaseUser -> Student, Advisor, Admin`)
- **Live paths:**
  - `backend/src/main/java/com/courseregdiu/user/entity/BaseUser.java`
  - `backend/src/main/java/com/courseregdiu/student/entity/Student.java`
  - `backend/src/main/java/com/courseregdiu/advisor/entity/Advisor.java`
  - `backend/src/main/java/com/courseregdiu/admin/entity/Admin.java`
- **Site feature:** Unified Authentication (`/login`) + Role-Specific Profiles & Portals (`/dashboard`, `/advisor`, `/admin`).
- **How it works:**
  - `BaseUser` uses `@Inheritance(strategy = InheritanceType.JOINED)` to hold shared `id`, `fullName`, `email`, `passwordHash`, `role`, `departmentCode`, and `phone` (mapped to the `users` table).
  - `Student extends BaseUser` adds `studentId` (e.g., `222-15-5001`), `batch`, `cgpa`, `completedCredits`, `onboardingCompleted`, and `assignedAdvisor`.
  - `Advisor extends BaseUser` adds `facultyId`, `designation`, `room`, `officeHours`, and `active`.
  - `Admin extends BaseUser` adds `adminCode`, `title`, and `active`.

### 2. Custom Domain Exception Hierarchy (`RuntimeException -> Custom Exceptions`)
- **Live paths:** `backend/src/main/java/com/courseregdiu/common/exception/`
- **Site feature:** Clean HTTP error responses (`400`, `401`, `403`, `404`, `409`) across all API endpoints without exposing stack traces.
- **How it works:**
  - `ResourceNotFoundException` and `InvalidApplicationStateException` (along with `InvalidCredentialsException`, `UnauthorizedAccessException`, `DuplicateApplicationException`, `BusinessValidationException`) inherit from `RuntimeException`.
  - `GlobalExceptionHandler` (`@RestControllerAdvice`) catches each subclass and maps it to its exact HTTP status code and JSON `ErrorResponse`.
