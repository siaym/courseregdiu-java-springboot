# PROJECT ANALYSIS — CourseRegDIU

## 1. Executive Summary
**CourseRegDIU** is an academic course registration and advising platform built for Daffodil International University (DIU). In its current state, it is a **Next.js 16 (App Router) + React 19 + TypeScript 5** full-stack application backed directly by **Supabase** (PostgreSQL 15+, Supabase Auth with Google OAuth, Row-Level Security, and PL/pgSQL RPC functions) and **Resend** for transactional emails.

For the Object-Oriented Programming (OOP) course conversion, the **existing Next.js frontend UI, styling, layouts, and components will be retained**, while all backend business logic, authentication, authorization, validation, and database persistence will be migrated to a **Java 21 + Spring Boot 3.x** REST API backend connecting to the **existing PostgreSQL database** (without recreating or modifying existing tables destructively).

---

## 2. Scope of Conversion (Student & Advisor Only)
Per project requirements, this academic demonstration focuses strictly on the two core academic roles:
1. **STUDENT (`student`)**:
   - Email/password login (replacing Google OAuth for demo).
   - Student dashboard showing active semester, registration window, assigned advisor, payment clearance, and current registration status.
   - Course catalog & batch-eligible course selection (including **General** and **Retake** classifications, plus `previousSection` and `desiredSection`).
   - Registration application review & atomic submission (`pending_advisor` status).
   - Application status tracking, withdrawal to draft (when not approved), and viewing advisor decision/notes.
   - Weekly schedule & academic history views, plus student profile & phone update.
2. **ADVISOR (`advisor`)**:
   - Email/password login.
   - Advisor dashboard with pending, approved, and not-applied advisee counts.
   - Advisor application queue filtered by semester, strictly isolated to advisees assigned via `advisor_assignments`.
   - Individual application review page showing student info, CGPA, completed credits, payment clearance, selected courses (general/retake), and section requests.
   - Approve (`approved`) or Reject (`rejected` with optional `advisor_notes`) actions with ownership validation and atomic state transition.
   - Advising history & advisee roster views, plus advisor profile view.

**Out of Scope**:
- Admin panel (`/admin/**`), bulk Excel roster importer, system settings toggles, and email authorization management UI are excluded from the Java backend scope.

---

## 3. Existing Frontend Pages & Components Inventory

### 3.1 Student & Shared Pages
- `/` (`src/app/page.tsx`) — Landing page (`LandingView`).
- `/login` (`src/app/login/page.tsx`) — Universal login page (`LoginPageView`, `EmailSignInForm`, `GoogleSignInButton`).
- `/dashboard` (`src/app/dashboard/page.tsx`) — Student home dashboard (`StudentHomeView`).
- `/courses` (`src/app/courses/page.tsx`) — Unified course catalog, batch-eligible courses, retake selection, and registration submission (`UnifiedCoursesWorkspace`, `CourseCatalogView`, `RegistrationCartView`).
- `/registration` (`src/app/registration/page.tsx`) — Registration workspace.
- `/student/tracking` (`src/app/student/tracking/page.tsx`) — Application status tracking, advisor notes, and withdraw action (`RegistrationTrackingView`).
- `/student/history` (`src/app/student/history/page.tsx`) — Approved past semester history (`AcademicHistoryView`).
- `/student/profile` (`src/app/student/profile/page.tsx`) — Student academic profile & phone update (`StudentProfileView`).
- `/schedule` (`src/app/schedule/page.tsx`) — Weekly routine grid (`WeeklyScheduleView`, `RoutineGrid`).

### 3.2 Advisor Pages
- `/advisor` (`src/app/advisor/page.tsx`) — Advisor dashboard (`AdvisorDashboardView`).
- `/advisor/queue` (`src/app/advisor/queue/page.tsx`) — Application Center with Pending / Approved / Not Applied tabs (`AdvisorQueueView`).
- `/advisor/review/[id]` (`src/app/advisor/review/[id]/page.tsx`) — Detailed application review & Approve/Reject controls (`AdvisorReviewView`).
- `/advisor/students` (`src/app/advisor/students/page.tsx`) — Advisee roster (`AdviseeRosterView`).
- `/advisor/history` (`src/app/advisor/history/page.tsx`) — Previously reviewed applications (`AdvisingHistoryView`).
- `/advisor/profile` (`src/app/advisor/profile/page.tsx`) — Advisor profile (`AdvisorProfileView`).

---

## 4. Existing Business Logic & Workflows

### 4.1 Student Registration Workflow
1. Student authenticates and lands on `/dashboard` (must have `onboarding_completed = true` or complete onboarding).
2. Active semester (`semesters.is_active = true`) and student's `batch` determine eligible general courses via `batch_semester_courses`.
3. Student selects 1–20 courses (no duplicate `course_id` in one term), marks each as `general` or `retake`, specifies `previousSection` and `desiredSection`, and declares payment status (`isPaid`).
4. On submission (`submitStudentRegistration`), backend verifies:
   - Active semester exists.
   - All `courseId`s exist and `is_active != false`.
   - General courses are eligible for the student's batch + semester; retake courses can be any active catalog course.
   - Any real UUID `sectionId` belongs to the `courseId` and `activeSemesterId`.
   - Existing registration for `(student_id, semester_id)` is not already `approved`.
   - Resolves assigned advisor from `advisor_assignments` (with `is_active = true`).
   - Atomically upserts `registrations` (status `pending_advisor`) and replaces `registration_items` with course snapshots (`course_code_snapshot`, `course_title_snapshot`, `credits_snapshot`, `category_snapshot`, `course_type`, `classification`).

### 4.2 Advisor Review Workflow
1. Advisor authenticates and opens `/advisor` or `/advisor/queue`.
2. Backend queries `advisor_assignments` where `advisor_id = currentAdvisorId` (or `advisor_profile_id`) and `semester_id = selectedSemesterId` and `is_active = true`.
3. Registrations for those assigned students are partitioned into:
   - **Pending**: `pending_advisor` or `rejected` (awaiting revision/re-review).
   - **Approved**: `approved`.
   - **Not Applied**: assigned students with no registration record for the semester.
4. Advisor opens `/advisor/review/[id]`; backend verifies advisor ownership before returning details.
5. Advisor submits `approve` or `reject` (with optional `notes`):
   - Only `pending_advisor` applications can be finalized.
   - On `approve`, backend locks referenced sections in deterministic order and validates `section.semester_id == registration.semester_id` and `section.enrolled_count <= section.capacity`.
   - Updates `registrations.status` to `approved` or `rejected`, sets `reviewed_at` and `advisor_notes`. Rejected records are **never** deleted.
