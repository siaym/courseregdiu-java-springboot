-- CourseRegDIU Independent PostgreSQL 16 Schema (Flyway V1)
-- Matches all Java 21 / Spring Boot JPA entities for hibernate.ddl-auto=validate

CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    department VARCHAR(20) NOT NULL,
    phone VARCHAR(30),
    avatar_url VARCHAR(500),
    onboarding_completed BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS admins (
    id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    admin_code VARCHAR(30) NOT NULL UNIQUE,
    title VARCHAR(120),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS advisors (
    id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    faculty_id VARCHAR(30) NOT NULL UNIQUE,
    designation VARCHAR(80),
    room_number VARCHAR(30),
    consultation_hours VARCHAR(255),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS students (
    id UUID PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    student_id VARCHAR(30) NOT NULL UNIQUE,
    batch VARCHAR(10) NOT NULL,
    cgpa NUMERIC(3,2) DEFAULT 0.00,
    completed_credits INTEGER DEFAULT 0,
    advisor_id UUID REFERENCES advisors(id),
    is_active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS departments (
    id UUID PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    faculty VARCHAR(160) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS batches (
    id UUID PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    code VARCHAR(30) NOT NULL UNIQUE,
    department_code VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS semesters (
    id UUID PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(80) NOT NULL,
    term_year INTEGER NOT NULL,
    season VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT FALSE,
    is_archived BOOLEAN NOT NULL DEFAULT FALSE,
    registration_starts_at TIMESTAMPTZ,
    registration_ends_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_semester_year_season UNIQUE (term_year, season)
);

CREATE TABLE IF NOT EXISTS courses (
    id UUID PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    credits NUMERIC(3,1) NOT NULL,
    department VARCHAR(20) NOT NULL,
    category VARCHAR(40) NOT NULL,
    description VARCHAR(500),
    theory_credits NUMERIC(3,1),
    lab_credits NUMERIC(3,1),
    prerequisite_codes VARCHAR(300),
    specialization_group VARCHAR(80),
    variant VARCHAR(40),
    course_level INTEGER,
    syllabus_url VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS sections (
    id UUID PRIMARY KEY,
    course_id UUID NOT NULL REFERENCES courses(id),
    semester_id UUID NOT NULL REFERENCES semesters(id),
    section_name VARCHAR(20) NOT NULL,
    capacity INTEGER NOT NULL DEFAULT 50,
    enrolled_count INTEGER NOT NULL DEFAULT 0,
    room VARCHAR(40),
    instructor_name VARCHAR(120),
    section_type VARCHAR(20) NOT NULL DEFAULT 'THEORY',
    parent_section_id UUID REFERENCES sections(id),
    schedule JSONB NOT NULL DEFAULT '[]'::jsonb,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_section_course_semester_name UNIQUE (course_id, semester_id, section_name)
);

CREATE TABLE IF NOT EXISTS batch_semester_courses (
    id UUID PRIMARY KEY,
    semester_id UUID NOT NULL REFERENCES semesters(id),
    batch_code VARCHAR(30) NOT NULL,
    course_id UUID NOT NULL REFERENCES courses(id),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_batch_sem_course UNIQUE (semester_id, batch_code, course_id)
);

CREATE TABLE IF NOT EXISTS semester_courses (
    id UUID PRIMARY KEY,
    semester_id UUID NOT NULL REFERENCES semesters(id),
    course_id UUID NOT NULL REFERENCES courses(id),
    is_offered BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_semester_course UNIQUE (semester_id, course_id)
);

CREATE TABLE IF NOT EXISTS specialization_offerings (
    id UUID PRIMARY KEY,
    semester_id UUID NOT NULL REFERENCES semesters(id),
    specialization_group VARCHAR(80) NOT NULL,
    is_offered BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_spec_offering UNIQUE (semester_id, specialization_group)
);

CREATE TABLE IF NOT EXISTS advisor_assignment_rules (
    id UUID PRIMARY KEY,
    advisor_id UUID NOT NULL REFERENCES advisors(id),
    semester_id UUID NOT NULL REFERENCES semesters(id),
    batch_code VARCHAR(30) NOT NULL,
    raw_expression VARCHAR(500) NOT NULL,
    id_prefix VARCHAR(40),
    start_suffix INTEGER,
    end_suffix INTEGER,
    parsed_ranges_json VARCHAR(2000),
    individual_ids VARCHAR(1000),
    is_all_in_batch BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS authorized_emails (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id),
    email VARCHAR(255) NOT NULL UNIQUE,
    email_type VARCHAR(40) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    reason VARCHAR(500),
    authorized_by UUID,
    authorized_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS payment_clearances (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES students(id),
    semester_id UUID NOT NULL REFERENCES semesters(id),
    status VARCHAR(30) NOT NULL,
    reference_code VARCHAR(80),
    notes VARCHAR(500),
    verified_by UUID,
    verified_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_payment_student_semester UNIQUE (student_id, semester_id)
);

CREATE TABLE IF NOT EXISTS payment_clearance_audit (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES students(id),
    semester_id UUID NOT NULL REFERENCES semesters(id),
    previous_status VARCHAR(30),
    new_status VARCHAR(30) NOT NULL,
    actor_id UUID,
    actor_email VARCHAR(255),
    notes VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS registrations (
    id UUID PRIMARY KEY,
    student_id UUID NOT NULL REFERENCES students(id),
    advisor_id UUID REFERENCES advisors(id),
    semester_id UUID NOT NULL REFERENCES semesters(id),
    status VARCHAR(30) NOT NULL,
    previous_section VARCHAR(30),
    desired_section VARCHAR(30),
    payment_cleared BOOLEAN NOT NULL DEFAULT FALSE,
    payment_reference VARCHAR(60),
    advisor_notes VARCHAR(1000),
    submitted_at TIMESTAMPTZ,
    reviewed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_registration_student_semester UNIQUE (student_id, semester_id)
);

CREATE TABLE IF NOT EXISTS registration_items (
    id UUID PRIMARY KEY,
    registration_id UUID NOT NULL REFERENCES registrations(id) ON DELETE CASCADE,
    course_id UUID NOT NULL REFERENCES courses(id),
    section_id UUID REFERENCES sections(id),
    course_type VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS audit_logs (
    id UUID PRIMARY KEY,
    actor_id UUID,
    actor_email VARCHAR(255),
    action VARCHAR(80) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(80),
    reason VARCHAR(500),
    details VARCHAR(2000),
    before_data VARCHAR(4000),
    after_data VARCHAR(4000),
    created_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE IF NOT EXISTS system_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(500) NOT NULL,
    updated_by UUID,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_reg_student_semester ON registrations(student_id, semester_id);
CREATE INDEX IF NOT EXISTS idx_reg_advisor_status ON registrations(advisor_id, status);
CREATE INDEX IF NOT EXISTS idx_sections_sem_course ON sections(semester_id, course_id);
CREATE INDEX IF NOT EXISTS idx_rules_sem_batch ON advisor_assignment_rules(semester_id, batch_code);
CREATE INDEX IF NOT EXISTS idx_audit_created_at ON audit_logs(created_at DESC);
