# DATABASE MAPPING — CourseRegDIU (Independent PostgreSQL Schema)

The Java Spring Boot backend uses a **completely independent, newly designed PostgreSQL schema** (no connection to or dependency on any external Supabase database).

| PostgreSQL Table | Java Entity Class | OOP Relationship / Key Columns |
| :--- | :--- | :--- |
| `users` | `BaseUser` (`@Inheritance(JOINED)`) | `id` (UUID PK), `full_name`, `email` (UNIQUE), `password_hash` (BCrypt), `role`, `department`, `phone`, `created_at`, `updated_at` |
| `students` | `Student extends BaseUser` | `id` (PK/FK -> `users.id`), `student_id` (UNIQUE), `batch`, `cgpa`, `completed_credits`, `advisor_id` (FK -> `advisors.id`) |
| `advisors` | `Advisor extends BaseUser` | `id` (PK/FK -> `users.id`), `faculty_id` (UNIQUE), `designation`, `room_number`, `consultation_hours` |
| `semesters` | `Semester` | `id` (UUID PK), `code` (UNIQUE), `name`, `term_year`, `season`, `is_active`, `registration_starts_at`, `registration_ends_at` |
| `courses` | `Course` | `id` (UUID PK), `code` (UNIQUE), `title`, `credits`, `department`, `category`, `description`, `is_active` |
| `sections` | `Section` | `id` (UUID PK), `course_id` (FK), `semester_id` (FK), `section_name`, `capacity`, `enrolled_count`, `room`, `instructor_name`, `schedule` (JSONB) |
| `registrations` | `Registration` | `id` (UUID PK), `student_id` (FK), `advisor_id` (FK), `semester_id` (FK), `status`, `previous_section`, `desired_section`, `payment_cleared`, `payment_reference`, `advisor_notes`, `submitted_at`, `reviewed_at`, UNIQUE `(student_id, semester_id)` |
| `registration_items` | `RegistrationItem` | `id` (UUID PK), `registration_id` (FK), `course_id` (FK), `section_id` (nullable FK), `course_type` (`GENERAL` / `RETAKE`), `status` |
