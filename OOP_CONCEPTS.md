# OOP CONCEPTS — CourseRegDIU Java Backend

This document explains how Object-Oriented Programming (OOP) principles are genuinely implemented in the **CourseRegDIU** Spring Boot backend (`backend/src/main/java/com/courseregdiu/`).

---

## 1. Encapsulation
- **What it means**: Bundling data (state) with the methods that operate on that data while hiding internal representation and enforcing invariants.
- **Where implemented**:
  - `BaseUser` (`user/entity/BaseUser.java`) keeps `email` and `phone` private and validates/normalizes mutations through `setEmail(...)` (lowercase/trim) and `updatePhone(...)` (7–20 char length validation, updates `updatedAt`).
  - `Registration` (`registration/entity/Registration.java`) keeps `status`, `items`, `submittedAt`, `reviewedAt`, and `advisorNotes` private, exposes `getItems()` as `Collections.unmodifiableList(items)`, and enforces all mutations through domain methods `submitForReview(...)`, `approve(...)`, `reject(...)`, and `withdrawToDraft()`.
  - `UserProfile` (`user/entity/UserProfile.java`) and `UserCredential` (`user/entity/UserCredential.java`) separate profile data from BCrypt password hashes so `passwordHash` is never exposed in any API DTO.
- **Why useful**: Prevents invalid state (e.g. approving a draft, self-approving by a student, or mutating `items` directly without attaching the parent `Registration`).

## 2. Abstraction
- **What it means**: Exposing high-level behavioral contracts while hiding implementation details.
- **Where implemented**:
  - `AuthenticationService` (`auth/service/AuthenticationService.java`) & `AuthenticationServiceImpl`
  - `RegistrationService` (`registration/service/RegistrationService.java`) & `RegistrationServiceImpl`
  - `ApplicationReviewService` (`registration/service/ApplicationReviewService.java`) & `ApplicationReviewServiceImpl`
  - `StudentService` (`student/service/StudentService.java`) & `StudentServiceImpl`
  - `AdvisorService` (`advisor/service/AdvisorService.java`) & `AdvisorServiceImpl`
  - `CourseService` (`course/service/CourseService.java`) & `CourseServiceImpl`
- **Why useful**: Controllers depend only on service interfaces (`@RestController` -> interface), enabling clean separation of concerns and easy unit testing/mocking.

## 3. Inheritance
- **What it means**: Defining shared attributes and behavior in a base class and specializing them in subclasses.
- **Where implemented**:
  - `BaseUser` (`user/entity/BaseUser.java`, `@MappedSuperclass`) defines shared institutional user attributes (`id`, `fullName`, `email`, `departmentCode`, `phone`, `avatarUrl`, `createdAt`, `updatedAt`) and abstract `getRole()`.
  - `UserProfile` (`user/entity/UserProfile.java`) extends `BaseUser`, adding academic/role-specific fields (`diuId`, `role`, `cgpa`, `completedCredits`, `batch`, `onboardingCompleted`) and overriding `getRole()` and `isActiveForLogin()`.
  - Custom exceptions (`ResourceNotFoundException`, `InvalidCredentialsException`, `UnauthorizedAccessException`, `DuplicateApplicationException`, `InvalidApplicationStateException`, `BusinessValidationException`) inherit from `RuntimeException`.
- **Why useful**: Eliminates duplicate identity fields while remaining 100% compatible with the existing single `public.profiles` PostgreSQL table.

## 4. Polymorphism
- **What it means**: Treating different concrete implementations uniformly through a shared interface or overridden method.
- **Where implemented**:
  - **Interface-based polymorphism**: `DashboardProvider` (`interfaces/DashboardProvider.java`) defines `supports(UserRole)` and `buildDashboard(UUID)`. Both `StudentServiceImpl` and `AdvisorServiceImpl` implement `DashboardProvider`. `HealthAndDashboardController` (`GET /api/dashboard`) injects `List<DashboardProvider>` and dispatches dynamically based on the authenticated user's `UserRole`.
  - **Method overriding**: `UserProfile` overrides `BaseUser.getRole()` and `Authenticatable.isActiveForLogin()`; `Registration` overrides `OwnableResource.isOwnedByStudent(UUID)`, `OwnableResource.isAccessibleByAdvisor(UUID)`, and `StatusTransitionable.validateTransition(...)`.
- **Why useful**: Adding a new role dashboard requires zero `if/else` chains in the controller—just another `DashboardProvider` bean.

## 5. Composition
- **What it means**: Building complex objects and services by combining other objects ("has-a" relationship).
- **Where implemented**:
  - `Registration` composes `List<RegistrationItem>` (`@OneToMany(mappedBy = "registration", cascade = CascadeType.ALL, orphanRemoval = true)`).
  - `Section` composes `List<ScheduleSlot>` (weekly class time slots).
  - Service classes compose repositories and `RegistrationMapper` via constructor injection.
- **Why useful**: Lifecycle of `RegistrationItem` is tied to its parent `Registration` aggregate, ensuring atomic persistence and clean domain boundaries.

## 6. Interfaces
- **What it means**: Defining pure contracts (`Authenticatable`, `OwnableResource`, `StatusTransitionable`, `DashboardProvider`) and service interfaces.
- **Where implemented**: `com.courseregdiu.interfaces.*` and all `*/service/*.java` interfaces.
- **Why useful**: Enforces consistent security/ownership checks (`OwnableResource`) and state validation (`StatusTransitionable`) across domain entities.

## 7. Exception Handling
- **What it means**: Separating error handling from normal control flow using typed domain exceptions.
- **Where implemented**:
  - Custom exceptions in `com.courseregdiu.common.exception.*`.
  - Centralized `@RestControllerAdvice` in `GlobalExceptionHandler` mapping each domain exception to its proper HTTP status (`401`, `403`, `404`, `409`, `400`) and `ErrorResponse` JSON.
- **Why useful**: Keeps controllers clean and guarantees safe, consistent error responses without leaking stack traces.

## 8. Collections
- **What it means**: Using Java's Collections Framework (`List`, `Set`, `Map`, `ArrayList`, `HashMap`, `HashSet`, `EnumMap`, `EnumSet`).
- **Where implemented**:
  - `EnumMap` & `EnumSet` in `ApplicationStatus` (`enums/ApplicationStatus.java`) for O(1) role-based state transition matrices.
  - `HashSet` in `RegistrationServiceImpl` to detect duplicate course selections in a submission and `CourseServiceImpl` for batch-eligible course IDs.
  - `HashMap` in `AdvisorServiceImpl` (`regByStudentId`) and `CourseServiceImpl` (`sectionsByCourse`) for efficient in-memory joins.
  - `ArrayList` in `AdvisorServiceImpl` (`pending`, `approved`, `rejected`, `notApplied` queues) and `Registration.items`.

## 9. Dependency Injection & Transactions
- **What it means**: Providing dependencies via constructors (`@Service`, `@RestController`) rather than instantiating them manually, and wrapping multi-step mutations in `@Transactional`.
- **Where implemented**:
  - Constructor injection in every controller and service.
  - `@Transactional` on `RegistrationServiceImpl.submitApplication(...)`, `RegistrationServiceImpl.withdrawToDraft(...)`, `ApplicationReviewServiceImpl.approveApplication(...)`, and `ApplicationReviewServiceImpl.rejectApplication(...)`.
- **Why useful**: Ensures atomic database commits—if any course validation, section capacity check, or item insert fails, the entire transaction rolls back cleanly.
