# EXISTING ARCHITECTURE — CourseRegDIU

## 1. Current System Topology
Currently, CourseRegDIU is a monolithic Next.js 16 application where:
- **UI Layer**: React Server Components (RSC) + Client Components (`src/components/**`) using Tailwind CSS 4 and Radix/shadcn-style UI primitives.
- **Server Layer**: Next.js Server Actions (`src/app/**/actions.ts`) and data services (`src/lib/**`) running inside Node.js.
- **Auth & Session Layer**: `@supabase/ssr` cookie-based sessions + `src/proxy.ts` (`src/lib/supabase/middleware.ts`) + Google OAuth (`/auth/callback/route.ts`) + `authorized_emails` domain/whitelist checks.
- **Database & Security Layer**: Supabase PostgreSQL with Row-Level Security (RLS) policies, triggers (`check_registration_state_transition`, `check_profile_privilege_escalation`), and `SECURITY DEFINER` PL/pgSQL RPCs (`submit_student_registration_atomic`, `finalize_advisor_review_atomic`, `resolve_student_advisor_from_rules`).

```
Browser (Next.js Client)
   │
   ├── RSC Page Loads ──► Next.js Server ──► @supabase/ssr ──► Supabase PostgreSQL (RLS + RPCs)
   └── Server Actions ──► Zod Validation ──► @supabase/ssr ──► Supabase PostgreSQL (RLS + RPCs)
                                                └── Resend API (Transactional Email)
```

---

## 2. Key Existing Files & Responsibilities

| Layer | Existing Files | Purpose |
| :--- | :--- | :--- |
| **Auth & Guards** | `src/lib/auth/roles.ts`, `src/lib/auth/email-authorization.ts`, `src/proxy.ts`, `src/lib/supabase/middleware.ts` | Session validation, role checks (`requireAuth`, `requireAdvisor`, `requireOnboarded`), `authorized_emails` lookup, dev-mode cookie fallback |
| **Student Services** | `src/lib/student/student-data-service.ts`, `src/app/courses/actions.ts`, `src/app/student/actions.ts` | Active semester, assigned advisor lookup, course catalog & batch eligibility, atomic registration submission, withdrawal to draft, phone update |
| **Advisor Services** | `src/lib/advisor/queue-service.ts`, `src/lib/advisor/review-service.ts`, `src/app/advisor/actions.ts`, `src/app/advisor/queue/actions.ts` | Advisor Application Center queue (pending/approved/notApplied), application detail view, atomic approve/reject |
| **Curriculum & Payment** | `src/lib/curriculum/batch-course-service.ts`, `src/lib/payment/payment-service.ts` | Batch-semester course eligibility, payment clearance status |
| **Validation** | `src/lib/validations/registration.ts`, `src/lib/validations/auth.ts` | Zod schemas for registration submission, advisor review, phone, onboarding |
| **Types** | `src/types/database.ts` | Full TypeScript definitions for all 25 PostgreSQL tables & RPCs |

---

## 3. What Will Be Retained vs. Replaced

### Retained
- **Next.js 16 Frontend**: All pages, layouts, `AppShell`, `Sidebar`, `Header`, `StudentHomeView`, `UnifiedCoursesWorkspace`, `RegistrationTrackingView`, `AcademicHistoryView`, `StudentProfileView`, `WeeklyScheduleView`, `AdvisorDashboardView`, `AdvisorQueueView`, `AdvisorReviewView`, `AdviseeRosterView`, `AdvisingHistoryView`, `AdvisorProfileView`, and all `src/components/ui/**` components.
- **PostgreSQL Schema & Data**: All existing tables, columns, enums, constraints, and records in Supabase PostgreSQL.

### Replaced
- **Backend Business Logic**: Replaced by **Java 21 + Spring Boot 3.x** services (`RegistrationService`, `ApplicationReviewService`, `CourseService`, `StudentService`, `AdvisorService`).
- **Authentication**: Google OAuth + Supabase Auth cookies replaced by **Email/Password + BCrypt + Stateless JWT (`Authorization: Bearer <token>`)** via Spring Security (`JwtAuthenticationFilter`, `JwtTokenProvider`).
- **Frontend Data Fetching & Mutations**: Direct `@supabase/ssr` queries and Server Actions replaced by a centralized **Spring Boot REST API client** (`src/lib/api/client.ts`) calling `http://localhost:8080/api/**` (configurable via `NEXT_PUBLIC_API_BASE_URL`).
