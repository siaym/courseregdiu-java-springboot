# CourseRegDIU — Original Backend Replacement Audit

**Audit Date:** 2026-12-11  
**Scope:** Complete comparison of the original Supabase-backed CourseRegDIU backend (`supabase/`, legacy Next.js server actions/services) against the new **Java 21 + Spring Boot 3.4.3** backend (`backend/`) and its **Next.js 16** frontend integration (`src/`).  
**Constraint Verification:** No application code was rewritten, no frontend UI was redesigned, and the original Supabase project/database (`supabase/`) was **not** modified or connected.

---

## 1. Executive Summary

The Java 21 + Spring Boot backend successfully reproduces the core **Student**, **Advisor**, and **Admin** REST workflows and passes its H2-backed test suite (`5/5`) and Next.js production build (`34` routes). However, **18 of 20 audited areas are `PARTIAL`** (with **2 `COMPLETE`**) due to critical security, concurrency, business-rule parity, and residual Supabase/mock wiring gaps.

### Top Critical Defects (P0)
1. **Unverified Google ID Token Claims (`AuthenticationServiceImpl.loginWithGoogle`)**: Calls Google `tokeninfo` and checks only `email != null` — **does not verify `aud`, `iss`, `exp`, or `email_verified`**. Additionally, `app.auth.allow-mock-google` trusts unverified client-supplied email/name, and the frontend login UI has no Google Sign-In integration yet.
2. **Section `enrolledCount` Never Incremented & Off-by-One Capacity (`ApplicationReviewServiceImpl`, `Section.java`)**: `approveApplication` locks sections and checks `hasCapacityForApproval()` (`enrolledCount <= capacity`, allowing +1 over-enrollment), **but never increments `enrolledCount`** on approval or adjusts counts on section reassignment.
3. **Production Profile Unsafe Defaults (`application.yml`, `application-prod.yml`)**: `spring.profiles.active` defaults to `prod`, `application-prod.yml` sets `hibernate.ddl-auto: update` and `app.demo.seed-enabled: true`, and `application.yml` embeds a fallback `JWT_SECRET`.
4. **Password Login & JWT Filter Ignore `AuthorizedEmail` / `isActiveForLogin()`**: Password login (`AuthenticationServiceImpl.login`) cannot authenticate authorized personal emails in `authorized_emails`, and `JwtAuthenticationFilter` trusts JWT claims without checking whether the user or authorized email was deactivated/revoked.
5. **No Real PostgreSQL Execution in This Environment**: Docker and `psql` are not installed on this machine; all backend tests ran against **H2 in `MODE=PostgreSQL`**, which does **not** prove PostgreSQL-specific DDL, JSONB, locking, or dialect compatibility.
6. **Residual Supabase & Mock Dependencies in `src/`**: `src/proxy.ts` (`updateSession`), `src/app/auth/callback/route.ts`, `src/app/unauthorized/page.tsx`, `src/app/admin/batches/actions.ts`, `src/app/admin/semesters/actions.ts`, `src/app/admin/actions.ts`, and `src/components/admin/admin-batch-course-studio.tsx` (`MOCK_COURSES`) still retain Supabase or mock references.

---

## 2. Summary Classification Matrix

| # | Audited Area | Status | Key Gap / Risk Summary |
|---|---|---|---|
| 1 | Authentication & Google OAuth | **PARTIAL** | `tokeninfo` lacks `aud`/`iss`/`exp`/`email_verified` checks; no frontend Google button; `src/proxy.ts` & `/auth/callback` still Supabase; non-`HttpOnly` JWT cookie + `localStorage`. |
| 2 | DIU Email Restrictions & Authorized Personal Emails | **PARTIAL** | Password login ignores `authorized_emails`; `loginWithGoogle` skips `isActiveForLogin()`; no `email_authorization_audit` table; `emailType` unvalidated. |
| 3 | Student Onboarding & Identity Validation | **PARTIAL** | No `DepartmentRepository` validation; `batch` length mismatch (DTO 20 vs Entity 10); fails if no active semester exists; no re-onboarding guard. |
| 4 | Advisor Assignment by Student ID Ranges | **PARTIAL** | `StudentIdRangeParser` overwrites multi-range expressions; rejects long unhyphenated IDs; ignores zero-padding width & Unicode dashes; silent row skips on import. |
| 5 | Multiple Advisor Batches & Ranges | **PARTIAL** | No overlap/conflict detection; wrong priority order (`All` can override specific rules); no cross-semester carryover; no rule edit/toggle endpoints. |
| 6 | Admin Management & Permissions | **PARTIAL** | No Admin user CRUD; no Advisor delete or duplicate `facultyId` check; no Student create/edit/deactivate; legacy `admin/actions.ts` still has Supabase/mock code. |
| 7 | Department, Batch & Semester Management | **PARTIAL** | No Department update/delete; no Batch update/toggle/delete (`batch-management-view.tsx` edit/toggle broken); Semester lacks `isArchived`, duplicate `(termYear, season)` check, and atomic advance. |
| 8 | Course Catalog & Spreadsheet Imports | **PARTIAL** | `Course` lacks `prerequisite_codes`, `theory_credits`, `lab_credits`, `specialization_group`, `level`; `semester_courses`, `specialization_offerings`, and `course_import_history` are missing/stubbed. |
| 9 | Batch-Specific Curriculum Configuration | **PARTIAL** | `RegistrationServiceImpl` injects `batchSemesterCourseRepository` but never validates it; `CourseServiceImpl` falls back to all courses if a batch has 0 configured courses; UI uses `MOCK_COURSES`. |
| 10 | Section & Lab Section Management | **PARTIAL** | Lab sections / theory+lab pairing **missing**; DIU 25/50 capacity defaults **missing**; `enrolledCount` never updated; no schedule conflict checks; no `GET/PATCH/DELETE /api/admin/sections`. |
| 11 | Registration & Retake Workflows | **PARTIAL** | Missing batch-semester eligibility check for `general` courses; blocks updating `PENDING_ADVISOR` applications (original allowed it); no credit limits (matches original). |
| 12 | Previous & Desired Section Selection | **COMPLETE** | `previousSection` & `desiredSection` validated (`@NotBlank`, max 30) and persisted; `sectionId` handles nullable/non-UUID placeholders and validates course/semester ownership. |
| 13 | Payment Declaration & Clearance | **PARTIAL** | Declaration & clearance status work end-to-end, but `payment_clearance_audit` table and audit drawer endpoint are missing. |
| 14 | Advisor Application Review | **PARTIAL** | Queue & ownership checks work, but `RegistrationApplicationResponse` omits `availableSections`, `paymentClearance` detail, `alternativeEmails`, and `prev/next` navigation IDs; `ADMIN` blocked from review service. |
| 15 | Approval, Rejection & Remarks | **PARTIAL** | State transitions & remarks work, but **`enrolledCount` is never incremented/decremented** and `hasCapacityForApproval()` has `<=` off-by-one bug. |
| 16 | Student & Advisor Dashboards | **COMPLETE** | Both `/dashboard` and `/advisor` are wired to Spring Boot endpoints with accurate summary counts and registration/advisor state. |
| 17 | Email Notifications through Resend | **PARTIAL** | Resend HTTP client & mock fallback work, but `sendAdvisorDecision` omits `studentId`, `advisorName`, course/section HTML table, and plain-text body. |
| 18 | Audit Logs & System Settings | **PARTIAL** | Wired to `/api/admin/audit` & `/api/admin/settings`, but `AuditLog` is capped at 100 rows without `before/after` JSONB or `advisor_assignment_history`; settings keys lack an allowlist. |
| 19 | Reports, History & Registration Statistics | **PARTIAL** | Admin stats, `/admin/registrations`, `/student/history`, and `/advisor/history` are wired, though `advisorName` is `null` in admin registrations and `/advisor/history` only queries active semester by default. |
| 20 | All Existing Frontend Integration Points | **PARTIAL** | Core pages use `src/lib/api/*`, but `src/proxy.ts`, `/auth/callback`, `/unauthorized`, `batches/actions.ts`, `semesters/actions.ts`, `admin/actions.ts`, `user-menu.tsx`, and `admin-batch-course-studio.tsx` retain Supabase/mock refs. |

---

## 3. Detailed Area-by-Area Audit

### Area 1: Authentication & Google OAuth — **PARTIAL**
- **Original:** `src/lib/auth/google.ts` (`signInWithGoogle`), `src/app/auth/callback/route.ts` (`exchangeCodeForSession`, `resolveEmailAuthorization`), `src/app/login/actions.ts`, `src/lib/supabase/middleware.ts` (`updateSession`).
- **Java & Frontend:** `AuthController.java` (`/api/auth/login`, `/api/auth/google`, `/api/auth/logout`, `/api/auth/me`), `AuthenticationServiceImpl.java`, `JwtTokenProvider.java`, `JwtAuthenticationFilter.java`, `SecurityConfig.java`, `src/lib/api/auth.ts`, `src/lib/api/client.ts`.
- **Defects & Missing Validations:**
  1. `AuthenticationServiceImpl.loginWithGoogle` calls `https://oauth2.googleapis.com/tokeninfo?id_token={token}` and only checks `tokenInfo != null && tokenInfo.get("email") != null`. It does **not** validate `aud` (Google Client ID), `iss`, `exp`, or `email_verified == "true"`.
  2. `app.auth.allow-mock-google=true` accepts unverified client-supplied `email` and `fullName`.
  3. `AuthController.loginWithGoogle` is missing `@Valid` on `@RequestBody GoogleLoginRequest`.
  4. No OAuth authorization-code redirect/callback flow exists in Java, and `login-view.tsx` / `email-sign-in-form.tsx` have no Google Sign-In button wired to `/api/auth/google` (`src/app/auth/callback/route.ts` still calls Supabase).
  5. `JwtAuthenticationFilter.doFilterInternal` never checks `BaseUser.isActiveForLogin()` or `AuthorizedEmail.isActive()`, so deactivated users remain authenticated until the 24h JWT expires.
  6. `src/lib/api/client.ts` (`setStoredJwt`) writes the JWT to `localStorage` and a non-`HttpOnly` `document.cookie` (`diu_jwt`), increasing XSS exposure.
  7. Auto-provisioned Google students default to hardcoded `"CSE"` and batch `"72"`.

### Area 2: DIU Email Restrictions & Authorized Personal Emails — **PARTIAL**
- **Original:** `20261119123000_authorized_email_identities.sql`, `20261123180000_system_settings.sql`, `src/lib/auth/email-authorization.ts`.
- **Java:** `AuthorizedEmail.java`, `AuthorizedEmailRepository.java`, `AuthenticationServiceImpl.java`, `SystemSettingService.java`, `AdminServiceImpl.java`.
- **Defects & Missing Validations:**
  1. `AuthenticationServiceImpl.login()` only queries `baseUserRepository.findByEmailIgnoreCase(...)` — authorized personal emails in `authorized_emails` **cannot** log in with a password, and revoking an email in `authorized_emails` does **not** block password login for the user's primary email.
  2. `loginWithGoogle()` does not check `resolvedUser.isActiveForLogin()` (a deactivated advisor can still log in via Google if their email is active).
  3. `AdminServiceImpl.authorizeEmail()` does not validate `emailType` against `primary_diu | alternative_personal | advisor_authorized | admin_authorized` or validate email format.
  4. `AdminServiceImpl.revokeAuthorizedEmail()` hard-deletes the row instead of soft-deactivating or writing to an `email_authorization_audit` table.

### Area 3: Student Onboarding & Identity Validation — **PARTIAL**
- **Original:** `20261119000000_student_onboarding.sql`, `20261119140000_p0_security_and_identity_remediation.sql`, `src/app/onboarding/actions.ts`.
- **Java & Frontend:** `StudentController.java` (`/api/student/onboarding`, `/api/student/profile/phone`), `StudentServiceImpl.java`, `OnboardingRequest.java`, `src/components/auth/onboarding-form.tsx`.
- **Defects & Missing Validations:**
  1. `OnboardingRequest.departmentCode` defaults to `"CSE"` without validating against `DepartmentRepository`; `onboarding-form.tsx` does not submit `departmentCode`.
  2. `OnboardingRequest.batch` allows 20 chars while `Student.batch` column has `length = 10`, risking a SQL length error for non-numeric batch strings.
  3. `StudentServiceImpl.completeOnboarding()` calls `courseService.requireActiveSemester()` when `student.getAdvisor() == null`, which **blocks onboarding** if no semester is active (original made advisor resolution non-blocking).
  4. No guard prevents re-submitting onboarding to overwrite an already-verified `studentId` / `batch`.

### Area 4: Advisor Assignment by Student ID Ranges — **PARTIAL**
- **Original:** `20261125030000_advisor_assignment_rules.sql`, `20261125040000_student_advisor_auto_resolution.sql`, `src/lib/import/student-id-range-parser.ts`.
- **Java:** `StudentIdRangeParser.java`, `AdvisorAssignmentRule.java`, `AdminServiceImpl.java`.
- **Defects & Missing Validations:**
  1. **Multi-range overwrite bug:** `StudentIdRangeParser.parse()` stores only a single `prefix`, `startSuffix`, `endSuffix` on `ParsedRange`, so comma-separated ranges silently overwrite earlier ranges.
  2. Long unhyphenated numeric IDs (e.g., `0242310005101001 to 0242310005101066`) are rejected (`"Range must use hyphenated DIU IDs"`).
  3. Zero-padded suffix width consistency (`001` vs `1`), Unicode dashes (`–`, `—`), compact ranges (`262-15-001-262-15-066`), and `"All students"` are not supported.
  4. `AdminServiceImpl.importRoster()` silently skips invalid rows instead of returning row-level error details.

### Area 5: Multiple Advisor Batches & Ranges — **PARTIAL**
- **Original:** `20261125030000`, `20261125040000`, `20261126010000_advisor_rules_carryover_across_semesters.sql`.
- **Java:** `AdminController.java`, `AdminServiceImpl.java`, `StudentServiceImpl.java`, `AdvisorAssignmentRuleRepository.java`.
- **Defects & Missing Validations:**
  1. No duplicate-rule or overlapping-range conflict detection on rule creation or roster import.
  2. `StudentServiceImpl.completeOnboarding()` orders rules by `createdAt DESC` instead of specificity (`individual_student` -> `id_range` -> `entire_batch`), allowing a newer `"All"` rule to override an individual/range rule.
  3. No cross-semester carryover of standing rules when the active semester has no rules.
  4. No `PATCH`/`PUT` endpoint to edit or toggle `active` on a rule, and `applyRuleToMatchingStudents()` unconditionally overwrites manual advisor assignments.

### Area 6: Admin Management & Permissions — **PARTIAL**
- **Original:** `20261125000000_admin_panel_foundation.sql`, `src/app/admin/**`.
- **Java:** `SecurityConfig.java`, `Admin.java`, `AdminController.java`, `AdminServiceImpl.java`.
- **Defects & Missing Validations:**
  1. No `Admin` user list/create/update/deactivate endpoints.
  2. `createAdvisor()` checks email uniqueness but not `facultyId` uniqueness; no advisor delete endpoint.
  3. No student create/edit/deactivate endpoints in `AdminController`.
  4. `src/app/admin/actions.ts`, `batches/actions.ts`, and `semesters/actions.ts` still contain legacy Supabase/mock code.

### Area 7: Department, Batch & Semester Management — **PARTIAL**
- **Original:** `20261118000000`, `20261125000000`, `20261126000000`, `src/app/admin/batches/actions.ts`, `src/app/admin/semesters/actions.ts`.
- **Java & Frontend:** `AdminController.java`, `AdminServiceImpl.java`, `Department.java`, `Batch.java`, `Semester.java`, `batch-management-view.tsx`, `semester-management-view.tsx`.
- **Defects & Missing Validations:**
  1. No update/delete endpoints for `Department`; no update/toggle/delete endpoints for `Batch`.
  2. In `batch-management-view.tsx`, editing a batch calls `createBatch` (failing on duplicate code) and toggling active status is a no-op.
  3. `Semester.java` lacks `isArchived`, and `createSemester()` does not pre-check duplicate `(termYear, season)` or `code`. `handleAdvanceTerm()` fails if the next semester already exists instead of reactivating it.

### Area 8: Course Catalog & Spreadsheet Imports — **PARTIAL**
- **Original:** `20261125010000_cse_curriculum_catalog.sql`, `src/app/admin/curriculum/actions.ts`.
- **Java:** `Course.java`, `CourseDto.java`, `CourseController.java`, `CourseServiceImpl.java`, `AdminServiceImpl.java`.
- **Defects & Missing Validations:**
  1. `Course.java` omits `prerequisite_codes`, `theory_credits`, `lab_credits`, `specialization_group`, `variant`, and `level` (`CourseDto` hardcodes `theoryCredits`, `labCredits`, `specializationGroup` to `null`).
  2. `semester_courses`, `specialization_offerings`, and `course_import_history` are **missing** in Java (`toggleSemesterCourseAction` and `upsertSpecializationOfferingAction` in `curriculum/actions.ts` are no-op stubs).
  3. `AdminServiceImpl.importCourses()` does not support `updateExisting` or per-row error reporting.

### Area 9: Batch-Specific Curriculum Configuration — **PARTIAL**
- **Original:** `20261120000000_batch_semester_courses.sql`, `src/lib/curriculum/batch-course-service.ts`.
- **Java & Frontend:** `BatchSemesterCourse.java`, `CourseServiceImpl.java`, `RegistrationServiceImpl.java`, `admin-batch-course-studio.tsx`.
- **Defects & Missing Validations:**
  1. `RegistrationServiceImpl` injects `batchSemesterCourseRepository` but **never uses it** to validate `general` course eligibility on submission.
  2. `CourseServiceImpl.getCourses()` marks **all** active courses as `eligibleForBatch = true` if a batch has zero configured `BatchSemesterCourse` rows.
  3. `admin-batch-course-studio.tsx` still imports `MOCK_COURSES` and `ACTIVE_MOCK_SEMESTER_LABEL` and hardcodes `["69", "60", "70", "59", "58"]`.

### Area 10: Section & Lab Section Management — **PARTIAL**
- **Original:** `20261119230000_diu_section_capacity_rules.sql`, `20261205010000_atomic_registration_and_finalization.sql`.
- **Java:** `Section.java`, `ScheduleSlot.java`, `AdminController.java`, `AdminServiceImpl.java`, `ApplicationReviewServiceImpl.java`.
- **Defects & Missing Validations:**
  1. **Lab sections / theory+lab pairing (`lab_sections`, `parent_section_id`)**: **MISSING** in Java.
  2. **DIU capacity defaults (25 lab / 50 theory)**: **MISSING** (`Section` defaults to `40`).
  3. **Schedule conflict validation**: **MISSING** (overlapping `ScheduleSlot` times are never checked).
  4. `AdminController` only exposes `POST /api/admin/sections` (ignores `schedule` in request body, lacks duplicate `(course, semester, sectionName)` check, and has no `GET`/`PATCH`/`DELETE` endpoints).

### Area 11: Registration & Retake Workflows — **PARTIAL**
- **Original:** `20261119220000`, `20261130000000`, `20261205010000` (`submit_student_registration_atomic`).
- **Java:** `RegistrationServiceImpl.java`, `Registration.java`, `RegistrationItem.java`, `ApplicationStatus.java`.
- **Defects & Missing Validations:**
  1. Missing batch-semester eligibility check for `general` courses.
  2. `RegistrationServiceImpl.submitApplication()` throws `DuplicateApplicationException` if status is `PENDING_ADVISOR`, preventing in-flight edits before review (even though `ApplicationStatus` permits `PENDING_ADVISOR -> PENDING_ADVISOR` and original `submit_student_registration_atomic` supported it).

### Area 12: Previous & Desired Section Selection — **COMPLETE**
- `SubmitRegistrationRequest` validates `previousSection` & `desiredSection` (`@NotBlank`, max 30 chars); `RegistrationServiceImpl` normalizes non-UUID/blank `sectionId` values to `null` and validates course & semester membership for real UUIDs.

### Area 13: Payment Declaration & Clearance — **PARTIAL**
- **Original:** `20261120010000_payment_clearance.sql` (`payment_clearances` + `payment_clearance_audit`), `admin-payment-clearance-view.tsx`.
- **Java:** `PaymentClearance.java`, `AdminServiceImpl.java`, `RegistrationServiceImpl.java`.
- **Gap:** Dedicated `payment_clearance_audit` table/endpoint (with `previous_status`/`new_status` for the UI audit drawer) is missing; only generic `audit_logs` entries are written.

### Area 14: Advisor Application Review — **PARTIAL**
- **Original:** `src/lib/advisor/queue-service.ts`, `src/lib/advisor/review-service.ts`, `src/app/advisor/actions.ts`.
- **Java:** `AdvisorController.java`, `AdvisorServiceImpl.java`, `ApplicationReviewServiceImpl.java`.
- **Gaps:**
  1. `RegistrationApplicationResponse` omits `availableSections` per course item, `paymentClearance` status detail, `student.alternativeEmails`, and `prevRegistrationId`/`nextRegistrationId`.
  2. `ApplicationReviewServiceImpl.requireAdvisor()` rejects `ADMIN` users even though `SecurityConfig` permits `hasAnyRole("ADVISOR", "ADMIN")` on `/api/advisor/**`.

### Area 15: Approval, Rejection & Remarks — **PARTIAL** *(Critical Defect)*
- **Java:** `ApplicationReviewServiceImpl.java`, `Registration.java`, `Section.java`.
- **Critical Defects:**
  1. `Section.java` has no `incrementEnrolledCount()` / `decrementEnrolledCount()` methods, so **`enrolledCount` is never updated** on `approveApplication()` or `reassignSection()`.
  2. `Section.hasCapacityForApproval()` checks `enrolledCount <= capacity` instead of `enrolledCount < capacity`, permitting over-enrollment by 1.

### Area 16: Student & Advisor Dashboards — **COMPLETE**
- `/dashboard` (`StudentController.getDashboard`) and `/advisor` (`AdvisorController.getApplications` / `getDashboard`) are wired to Spring Boot and return all required status, counts, and advisor/semester metadata.

### Area 17: Email Notifications through Resend — **PARTIAL**
- **Java:** `EmailNotificationService.java` uses Resend API with mock fallback on submission and decision, but `sendAdvisorDecision` omits `studentId`, `advisorName`, the HTML course/section table, and the plain-text (`text`) body present in `src/lib/email/resend.ts`.

### Area 18: Audit Logs & System Settings — **PARTIAL**
- `/admin/audit` and `/admin/settings` are wired to `AuditLogService` and `SystemSettingService`, but `AuditLogService` caps results at 100 rows without pagination/filtering or `before_data`/`after_data` JSONB, and `SettingsController.updateAdminSetting` lacks a key allowlist.

### Area 19: Reports, History & Registration Statistics — **PARTIAL**
- `/admin`, `/admin/registrations`, `/student/history`, and `/advisor/history` are wired to Spring Boot; however, `advisorName` is mapped to `null` in `/admin/registrations`, `season` is hardcoded to `"spring"` in `/student/history/page.tsx`, and `/advisor/history` defaults to the active semester only.

### Area 20: All Existing Frontend Integration Points — **PARTIAL**
- **Still using Supabase:** `src/proxy.ts` (`updateSession`), `src/app/auth/callback/route.ts`, `src/app/unauthorized/page.tsx` (`clearSession`), `src/app/admin/batches/actions.ts`, `src/app/admin/semesters/actions.ts`, `src/app/admin/actions.ts`, plus unused legacy `src/app/*/actions.ts` and `src/lib/supabase/*`.
- **Still using `src/lib/mock/*`:** `src/components/admin/admin-batch-course-studio.tsx` (`MOCK_COURSES`, `ACTIVE_MOCK_SEMESTER_LABEL`), `src/components/shell/user-menu.tsx` (fallback mock profile), `src/components/ui/status-badge.tsx` (`@/lib/mock/helpers`), and type-only imports from `@/lib/mock/data`.

---

## 4. Cross-Cutting Database, Security & Concurrency Audit

| Category | Findings |
|---|---|
| **Database Schema & Constraints** | `Section` lacks a unique constraint on `(course_id, semester_id, section_name)`. `Semester` lacks a unique constraint on `(term_year, season)`. `AdvisorAssignmentRule` lacks uniqueness/overlap constraints. `application-prod.yml` uses `spring.jpa.hibernate.ddl-auto: update` instead of `validate` + Flyway/Liquibase migrations. |
| **Transactions & Concurrency** | `@Transactional` and pessimistic locks (`findByStudentIdAndSemesterIdForUpdate`, `findByIdForUpdate`, `findAllByIdInForUpdate`) are properly placed on registration submission and review, **but** capacity enforcement is broken because `Section.enrolledCount` is never incremented/decremented. |
| **JWT, OAuth & Password Security** | BCrypt password hashing is properly used and password hashes are excluded from DTOs. However: (1) `tokeninfo` lacks `aud`/`iss`/`exp`/`email_verified` checks; (2) `JWT_SECRET` has a hardcoded fallback in `application.yml`; (3) `application-prod.yml` enables demo password seeding (`DiuDemo@2026`) by default; (4) `JwtAuthenticationFilter` does not check live account/email revocation; (5) frontend stores JWT in `localStorage` and non-`HttpOnly` cookie. |
| **Role & Ownership Checks** | `SecurityConfig` and `Registration.isOwnedByStudent` / `isAccessibleByAdvisor` enforce role and ownership boundaries well for students and advisors, except `ApplicationReviewServiceImpl.requireAdvisor` blocks `ADMIN` from `/api/advisor/**` review endpoints. |
| **Error Handling** | `GlobalExceptionHandler` (`@RestControllerAdvice`) cleanly maps custom exceptions (`ResourceNotFoundException`, `InvalidCredentialsException`, `UnauthorizedAccessException`, `DuplicateApplicationException`, `InvalidApplicationStateException`, `BusinessValidationException`) and `@Valid` errors without leaking stack traces. |

---

## 5. Testing & Verification Status

- **Backend (`cd backend; .\mvnw.cmd clean package`):** `BUILD SUCCESS` — 109 main Java files compiled, **5/5 tests passed** (`CourseRegDiuIntegrationTest`: 4/4, `RegistrationDomainUnitTest`: 1/1) using **H2 in `MODE=PostgreSQL`**.
- **Frontend (`npm run build`):** Exited with code `0` — Next.js 16.4.6 (Turbopack) and TypeScript passed across all 34 routes.
- **Real PostgreSQL Integration Tests:** **NOT EXECUTED** — Docker and `psql` are not installed in this environment. H2 `MODE=PostgreSQL` does not guarantee PostgreSQL behavior for JSONB queries, pessimistic row locks (`FOR UPDATE`), or schema validation.

---

## 6. Prioritized Remediation Roadmap

1. **P0 — Security & Data Integrity:**
   - Verify Google ID token `aud`, `iss`, `exp`, and `email_verified` via Google's official token verifier; disable `allow-mock-google` outside local tests; remove hardcoded `JWT_SECRET` fallback and set `app.demo.seed-enabled=false` + `ddl-auto=validate` (with Flyway) in `prod`.
   - Fix `Section.hasCapacityForApproval()` (`enrolledCount < capacity`) and increment/decrement `enrolledCount` on `approveApplication` and `reassignSection`.
   - Enforce `BaseUser.isActiveForLogin()` and `AuthorizedEmail.isActive()` in `login()`, `loginWithGoogle()`, and `JwtAuthenticationFilter`.
2. **P1 — Functional & Business Rule Parity:**
   - Validate `BatchSemesterCourse` eligibility for `general` courses in `RegistrationServiceImpl` and fix `CourseServiceImpl` empty-batch fallback.
   - Fix `StudentIdRangeParser` multi-range overwrite, unhyphenated long IDs, zero-padding width, and rule specificity ordering + cross-semester carryover.
   - Add missing Admin CRUD endpoints (Batch update/toggle/delete, Semester archive/advance, Section GET/PATCH/DELETE + 25/50 capacity rules + schedule conflict check, Rule edit/toggle).
3. **P2 — Frontend Cleanup & Real PostgreSQL Verification:**
   - Replace `src/proxy.ts`, `src/app/auth/callback/route.ts`, `src/app/unauthorized/page.tsx`, `batches/actions.ts`, `semesters/actions.ts`, `admin/actions.ts`, and `admin-batch-course-studio.tsx` mock/Supabase calls with Spring Boot APIs, and add Google Sign-In UI.
   - Execute integration tests against a real PostgreSQL 16 instance (via Docker or Railway).
