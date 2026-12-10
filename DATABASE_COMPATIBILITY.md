# DATABASE COMPATIBILITY REPORT — CourseRegDIU

## 1. Compatibility Principles
Per project rules:
- Reuse the existing PostgreSQL schema (`public.*`) without dropping tables, renaming columns, deleting existing records, or running `ddl-auto=create/update`.
- Spring Boot JPA will use `spring.jpa.hibernate.ddl-auto=validate` (or `none` in profiles where PostgreSQL-specific `TEXT[]` / `JSONB` / enum types need custom Hibernate mapping).

---

## 2. Existing Table-to-Entity Mapping

| Existing PostgreSQL Table | Java Entity | Key Columns & Types | Notes |
| :--- | :--- | :--- | :--- |
| `public.departments` | `Department` | `id` (UUID PK), `code` (VARCHAR(10) UNIQUE), `name` (TEXT), `faculty` (TEXT), `created_at` | Read-only reference |
| `public.profiles` | `UserProfile` | `id` (UUID PK), `diu_id`, `full_name`, `email` (UNIQUE), `role` (`user_role` enum), `department_code`, `cgpa` (`NUMERIC(3,2)`), `completed_credits`, `phone`, `avatar_url`, `onboarding_completed`, `batch`, `created_at`, `updated_at` | Shared user table for `student` and `advisor` |
| `public.semesters` | `Semester` | `id` (UUID PK), `year`, `season` (`semester_season`), `name`, `code`, `is_active`, `is_archived`, `registration_starts_at`, `registration_ends_at`, `created_at`, `updated_at` | Active semester lookup |
| `public.courses` | `Course` | `id` (UUID PK), `code` (UNIQUE), `title`, `credits` (`NUMERIC(3,1)`), `department_code`, `prerequisite_codes` (`TEXT[]`), `syllabus_url`, `category`, `theory_credits`, `lab_credits`, `specialization_group`, `variant`, `description`, `is_active` | `TEXT[]` mapped cleanly via Hibernate `JdbcTypeCode(SqlTypes.ARRAY)` or converter |
| `public.sections` | `Section` | `id` (UUID PK), `course_id` (FK), `semester_id` (FK), `section_name`, `capacity`, `enrolled_count`, `room`, `schedule` (`JSONB`), `instructor_name` | `JSONB` mapped via `@JdbcTypeCode(SqlTypes.JSON)` or String/ObjectMapper |
| `public.batch_semester_courses` | `BatchSemesterCourse` | `id` (UUID PK), `semester_id` (FK), `batch` (TEXT), `course_id` (FK), `is_active` | Determines general course eligibility |
| `public.advisor_profiles` | `AdvisorProfile` | `id` (UUID PK), `profile_id` (FK -> `profiles.id`), `full_name`, `designation`, `email`, `phone`, `department_code`, `room_number`, `schedule`, `is_active` | Extended advisor metadata |
| `public.advisor_assignments` | `AdvisorAssignment` | `id` (UUID PK), `advisor_id` (FK -> `profiles.id`), `advisor_profile_id` (FK -> `advisor_profiles.id`), `student_id` (FK -> `profiles.id`), `semester_id` (FK), `is_active`, `assigned_at` | Authoritative student-to-advisor isolation |
| `public.registrations` | `Registration` | `id` (UUID PK), `student_id` (FK), `semester_id` (FK), `status` (`registration_status`), `submitted_at`, `advisor_id` (FK), `reviewed_at`, `advisor_notes`, `payment_cleared`, `payment_reference`, `previous_section`, `desired_section` | Unique on `(student_id, semester_id)` |
| `public.registration_items` | `RegistrationItem` | `id` (UUID PK), `registration_id` (FK), `section_id` (nullable FK), `course_id` (FK), `course_code_snapshot`, `course_title_snapshot`, `credits_snapshot`, `category_snapshot`, `classification`, `course_type`, `status` | `section_id` is nullable for desired-section submissions |
| `public.payment_clearances` | `PaymentClearance` | `id` (UUID PK), `student_id` (FK), `semester_id` (FK), `is_cleared`, `cleared_amount`, `payment_reference` | Read for student clearance display |

---

## 3. Password Storage Gap & Backward-Compatible Solution

### Finding
In the existing Supabase schema, `public.profiles` delegates authentication to `auth.users` (Google OAuth) and **does not contain a `password_hash` column**.

### Backward-Compatible Solution
To support email/password authentication with **BCrypt** without altering or breaking any existing `public.profiles` columns, triggers, or Supabase RLS policies:
1. **Option A (Recommended — Zero Modification to Existing Tables)**: Create a single additive, non-destructive table `public.user_credentials` (`profile_id UUID PRIMARY KEY REFERENCES public.profiles(id) ON DELETE CASCADE`, `password_hash VARCHAR(255) NOT NULL`, `updated_at TIMESTAMPTZ NOT NULL DEFAULT now()`).
   - Existing `profiles` table and all existing rows remain 100% untouched.
   - `user_credentials` only stores BCrypt hashes (never plain text) and is never exposed in any API DTO.
2. **Development Demo Password Initializer**:
   - A `dev`-profile `CommandLineRunner` (`DemoPasswordInitializer`) checks existing `student` and `advisor` profiles and, if they do not yet have a `user_credentials` row, initializes a BCrypt-hashed demo password (configurable via environment variable, e.g. `APP_DEMO_DEFAULT_PASSWORD`) without overwriting any existing credential or profile data.
   - In `local-h2` test/demo mode (when running without external Supabase credentials), it seeds sample DIU student/advisor/course/semester/assignment records in-memory so the application is immediately runnable and testable.

---

## 4. PostgreSQL Custom Enum Compatibility
The existing PostgreSQL database uses native enum types:
- `user_role`: `'student'`, `'advisor'`, `'department_head'`, `'admin'`
- `registration_status`: `'draft'`, `'pending_advisor'`, `'approved'`, `'rejected'`, `'dropped'`
- `semester_season`: `'spring'`, `'summer'`, `'fall'`

In Java JPA entities:
- Enum values are mapped cleanly via JPA `@Enumerated(EnumType.STRING)` or a custom `@Converter(autoApply = false)` that maps lowercase DB values (`"pending_advisor"`, `"student"`, `"advisor"`) to Java enum constants (`ApplicationStatus.PENDING_ADVISOR`, `UserRole.STUDENT`, `UserRole.ADVISOR`), and uses `@JdbcTypeCode(SqlTypes.NAMED_ENUM)` (Hibernate 6.2+) or `columnDefinition` compatibility for PostgreSQL native enums.
