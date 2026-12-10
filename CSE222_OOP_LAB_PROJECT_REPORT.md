<div align="center">

# CourseRegDIU: Object-Oriented University Course Registration, Advising & Academic Administration Platform

### Submitted By

| Student Name | Student ID |
|---|---|
| Syful Islam Siyam | 252-15-321 |
| Nabila Razia Neha | 252-15-440 |

**LAB PROJECT REPORT**

This Report is presented in Partial Fulfillment of the course  
**CSE222: Object Oriented Programming Lab** in the Department of Computer Science and Engineering

**DAFFODIL INTERNATIONAL UNIVERSITY**  
Dhaka, Bangladesh  
11/12/2026

</div>

---

## DECLARATION

We hereby declare that this project has been carried out by us under the supervision of **Z N M Zarif Mahmud (ZZM)**, **Lecturer**, Department of Computer Science and Engineering, Daffodil International University. We further declare that neither this project nor any part of it has been submitted elsewhere for the award of any degree or diploma.

**Supervised by:**  
Z N M Zarif Mahmud (ZZM)  
Lecturer  
Department of CSE, Daffodil International University

**Submitted by:**  
- Syful Islam Siyam, ID: 252-15-321  
- Nabila Razia Neha, ID: 252-15-440  

Department of CSE, Daffodil International University

---

## ACKNOWLEDGEMENT

First, we express our heartfelt gratitude to the Almighty for enabling us to complete this project successfully.

We are deeply indebted to our supervisor, **Z N M Zarif Mahmud (ZZM)**, **Lecturer**, Department of CSE, Daffodil International University, whose continuous guidance, patience, and constructive feedback on the object-oriented architecture, transactional integrity, security design, and full-stack engineering shaped every stage of this work.

We would like to convey our sincere gratitude to the Head of the Department of CSE and to the other faculty members and staff for their kind cooperation throughout the course of this project.

We also thank our course mates at Daffodil International University for the discussions that helped refine our understanding of Java object-oriented design, Spring Boot layered architecture, and university advising workflows.

Finally, we gratefully acknowledge the constant support, encouragement, and patience of our parents and families, without whom this work would not have been possible.

---

## ABSTRACT

University course registration at scale requires strict enforcement of academic eligibility, advisor assignment rules, section capacities, payment clearance, and role-based access control. In the original **CourseRegDIU** prototype, backend business logic was distributed across Next.js Server Actions, Supabase RPC functions, and database Row-Level Security (RLS) policies, making object-oriented domain modeling, transactional unit testing, and portable self-hosting difficult to demonstrate within an Object-Oriented Programming (OOP) curriculum.

This project re-architects and implements the complete **CourseRegDIU** backend in **Java 21** and **Spring Boot 3.4.3** backed by an **independent PostgreSQL 16** relational schema (managed via **Flyway** migrations) while preserving the existing **Next.js 16 + React + TypeScript + Tailwind CSS** frontend. The backend applies core OOP principles—encapsulation, abstraction, `JOINED` inheritance (`BaseUser` → `Student`, `Advisor`, `Admin`), interface-based polymorphism, composition, custom domain exceptions, Java Collections, enums, and declarative `@Transactional` boundaries—across all university workflows.

Key engineering contributions include: (1) stateless JWT and `HttpOnly` cookie authentication with BCrypt password hashing, Google ID token verification (`aud`, `iss`, `exp`, `email_verified`), DIU domain restriction, and live user/email revocation enforcement; (2) a deterministic `StudentIdRangeParser` supporting multi-range, compact, unhyphenated, and `"All"` batch expressions with specificity ranking (`individual_student > id_range > entire_batch`), overlap detection, and cross-semester carryover; (3) transactional registration and advisor review with pessimistic locking (`PESSIMISTIC_WRITE`), strict section capacity enforcement (`enrolledCount < capacity`), theory/lab section pairing, and schedule conflict detection; and (4) complete administrative management (12 Next.js `/admin/*` views) covering departments, batches, semesters, curriculum imports, payment clearance audits, Resend email notifications, and structured audit logs.

Verification via Maven (`.\mvnw.cmd clean package`) compiles 115 main Java source files and passes **8/8** automated unit and integration tests (on H2 in PostgreSQL compatibility mode), while the Next.js production build (`npm run build`) compiles all **34** application routes with zero TypeScript errors.

---

## TABLE OF CONTENTS

- **CHAPTER 1: INTRODUCTION**
  - 1.1 Introduction
  - 1.2 Motivation
  - 1.3 Problem Statement
  - 1.4 Engineering & Research Questions
  - 1.5 Project Objectives
  - 1.6 Expected Outcome
  - 1.7 Report Layout
- **CHAPTER 2: LITERATURE REVIEW**
  - 2.1 Introduction
  - 2.2 Related Work on University Course Registration Systems
  - 2.3 Role-Based Access Control and Institutional Identity Management
  - 2.4 Object-Oriented Layered Architecture in Enterprise Java
  - 2.5 Concurrency Control and Transactional Integrity
  - 2.6 Gap Analysis
  - 2.7 Scope of the Project
- **CHAPTER 3: REQUIREMENT ANALYSIS AND FEASIBILITY STUDY**
  - 3.1 Introduction
  - 3.2 Feasibility Study (Technical, Economic, Operational, Schedule, Legal/Ethical)
  - 3.3 Requirement Collection and Analysis
  - 3.4 Functional Requirements
  - 3.5 Non-Functional Requirements
  - 3.6 Use Case Overview
  - 3.7 Academic Domain & Seeded Cohort Description
  - 3.8 Registration & ID-Range Resolution Pipeline
  - 3.9 Design Requirements Derived from the Feasibility Study
- **CHAPTER 4: DESIGN SPECIFICATION**
  - 4.1 Introduction
  - 4.2 System Architecture & Request Sequence Flow
  - 4.3 Object-Oriented & Domain Model Design
    - 4.3.1 Encapsulation, Inheritance, Abstraction, and Polymorphism
    - 4.3.2 Transaction Boundaries, Locking, and Capacity Control
    - 4.3.3 Object-Oriented Class Diagram
    - 4.3.4 Student ID Range Parsing & Advisor Resolution Mechanism
  - 4.4 Database Design
  - 4.5 Interface Design
- **CHAPTER 5: IMPLEMENTATION AND RESULT**
  - 5.1 Introduction
  - 5.2 Implementation Environment and Tools
  - 5.3 Security & Persistence Configuration
  - 5.4 Seeded Demo Cohort & Academic Data
  - 5.5 Automated Testing Strategy
  - 5.6 Verification & Build Results
  - 5.7 Security & Capacity Audit Results
  - 5.8 OOP Concepts Implementation Matrix
  - 5.9 Application Interface & Workflow Views
- **CHAPTER 6: IMPACT ON SOCIETY, ENVIRONMENT AND SUSTAINABILITY**
  - 6.1 Impact on Society
  - 6.2 Impact on Environment
  - 6.3 Ethical Considerations
  - 6.4 Sustainability Plan
- **CHAPTER 7: CONCLUSION AND FUTURE WORK**
  - 7.1 Summary of the Study
  - 7.2 Limitations
  - 7.3 Future Work
  - 7.4 Conclusion
- **REFERENCES**
- **APPENDIX**
  - Appendix A: Domain Enums & State Transitions
  - Appendix B: Spring Boot REST API Endpoints
  - Appendix C: PostgreSQL Schema Summary (`V1__init_schema.sql`)
  - Appendix D: Reproduction & Run Commands
  - Appendix E: Project Repository

---

## LIST OF FIGURES

- Figure 3.1: Use Case Diagram of the CourseRegDIU Platform
- Figure 3.2: Student Registration & Advisor Resolution Pipeline
- Figure 4.1: High-Level System Architecture
- Figure 4.2: Registration Submission & Advisor Approval Sequence Diagram
- Figure 4.3: OOP Class Diagram of the CourseRegDIU Domain & Service Layers
- Figure 4.4: Student ID Range Parsing & Specificity Resolution Flow
- Figure 4.5: Entity-Relationship Diagram of the Independent PostgreSQL Database
- Figure 5.1: Student Dashboard Overview (`/dashboard`)
- Figure 5.2: Student Section & Lab Subgroup Selection (`/courses`)
- Figure 5.3: Student Course Registration Workspace (`/courses`)
- Figure 5.4: Advisor Portal Dashboard (`/advisor`)
- Figure 5.5: Advisor Assigned Students Roster (`/advisor/students`)

---

## LIST OF TABLES

- Table 3.1: Functional Requirements Summary
- Table 3.2: Non-Functional Requirements Summary
- Table 4.1: Service & Infrastructure Topology
- Table 5.1: Implementation Environment and Tools
- Table 5.2: Security & Database Configuration Summary
- Table 5.3: Seeded Demo Cohort & Academic Records
- Table 5.4: Automated Backend & Frontend Verification Results
- Table 5.5: Security & Data Integrity Remediation Audit
- Table 5.6: OOP Concepts Mapping to Java Classes

---

# CHAPTER 1: INTRODUCTION

## 1.1 Introduction

Course registration is one of the most critical operational workflows in any university. Each semester, thousands of students must verify their institutional identity, confirm tuition payment clearance, select general curriculum courses for their batch as well as retake courses, choose compatible theory and lab sections without timetable clashes, and submit their registration for academic advisor approval. Advisors must review assigned student applications, adjust sections when required, and approve or reject submissions with documented remarks. Meanwhile, university administrators manage departments, batches, semesters, course catalogs, advisor assignment rules, authorized personal email exceptions, and system-wide audit logs.

The existing **CourseRegDIU** application provided a modern Next.js 16 user interface tailored to Daffodil International University (DIU), backed originally by Supabase (PostgreSQL, GoTrue Auth, RPCs, and Server Actions). While effective as a rapid prototype, coupling business logic to Next.js Server Actions and vendor-specific database functions limited its suitability for a formal **Java Object-Oriented Programming** architecture and created tight vendor lock-in.

This project transforms the backend of **CourseRegDIU** into an independent, strongly typed **Java 21 + Spring Boot 3.4.3** REST API backed by a standalone **PostgreSQL 16** database, while preserving the existing Next.js frontend design and user experience.

## 1.2 Motivation

Three practical and academic observations motivated this project:

1. **Demonstrating Authentic OOP in a Real-World System:** Academic OOP projects frequently stop at toy console programs. Rebuilding a complete university registration engine in Java 21 demonstrates encapsulation, inheritance, polymorphism, abstraction, composition, exception handling, and transactions in a realistic domain.
2. **Eliminating Fragmented Backend Logic:** In the original codebase, validation and persistence were split across client helpers, Next.js Server Actions, and SQL RPCs. Consolidating all business rules inside a layered Spring Boot service architecture establishes a single source of truth.
3. **Database Independence & Vendor Portability:** Running an independent PostgreSQL 16 schema with Flyway migrations (`V1__init_schema.sql`) and Docker Compose allows the system to run locally, in university labs, or on Railway without modifying or depending on the original Supabase project.

## 1.3 Problem Statement

Given an existing Next.js 16 frontend for DIU course registration, advising, and administration, the problem addressed by this project is to design, implement, and verify a complete **Java 21 + Spring Boot 3.4.3** backend and **independent PostgreSQL 16** schema that:
- (i) authenticates students, advisors, and administrators via BCrypt password login and verified Google ID tokens while enforcing `@diu.edu.bd` domain rules and authorized personal email exceptions;
- (ii) models users, academic entities, registration applications, payment clearances, and audit records using sound OOP principles;
- (iii) enforces registration eligibility, lab/theory section pairing, schedule conflict detection, advisor ID-range resolution, and transactional section capacity control; and
- (iv) integrates seamlessly with all existing Next.js student, advisor, onboarding, and 12 admin routes without altering the original Supabase database.

## 1.4 Engineering & Research Questions

1. **RQ1 — Architecture & OOP Modeling:** How can a university course registration domain (users, courses, sections, registrations, payment clearances, and rules) be modeled in Java 21 using `JOINED` inheritance, interfaces, encapsulation, and composition without creating unnecessary ORM complexity?
2. **RQ2 — Transactional Capacity & Concurrency:** How can section capacity limits (`50` theory / `25` lab) and duplicate registration prevention be enforced safely under concurrent advisor approvals and student submissions?
3. **RQ3 — Deterministic Advisor Resolution:** How can heterogeneous DIU student ID range expressions (multi-ranges, compact ranges, unhyphenated numeric IDs, `"All"` batch rules) be parsed, checked for overlaps, and resolved with strict specificity (`individual > range > batch`) and cross-semester carryover?
4. **RQ4 — Security & Identity Governance:** How can Google OAuth ID tokens, `HttpOnly` JWT cookies, live user deactivation, and authorized personal email revocation be enforced consistently across stateless REST endpoints?
5. **RQ5 — Frontend Parity & Legacy Isolation:** Can the existing Next.js 16 frontend (Student, Advisor, and all 12 `/admin/*` views) operate exclusively against the Spring Boot REST API with zero active Supabase dependencies?

## 1.5 Project Objectives

- Design and implement a layered Spring Boot 3.4.3 backend (`controller`, `service`, `repository`, `entity`, `dto`, `security`, `config`).
- Design an independent PostgreSQL 16 schema managed by Flyway (`V1__init_schema.sql`) with `ddl-auto=validate` in production.
- Implement JWT + `HttpOnly` cookie authentication, BCrypt hashing, Google ID token verification (`aud`, `iss`, `exp`, `email_verified`), and live revocation checks in `JwtAuthenticationFilter`.
- Implement the complete Student, Advisor, and Admin workflows, including `StudentIdRangeParser`, `BatchSemesterCourse` eligibility, theory/lab section pairing, schedule conflict checks, `PaymentClearanceAudit`, `EmailNotificationService` (Resend), and `AuditLogService`.
- Migrate all active Next.js pages and components to `src/lib/api/*` and BFF Server Action proxies.
- Verify the system via JUnit 5 / MockMvc integration tests and Next.js production builds.

## 1.6 Expected Outcome

The expected outcome is a production-structured, fully documented Java 21 + Spring Boot backend paired with the existing Next.js frontend, verified by automated tests (`8/8` passing) and a clean Next.js build (`34` routes), demonstrating real-world OOP engineering for **CSE222: Object Oriented Programming Lab**.

## 1.7 Report Layout

Chapter 2 reviews related literature on registration systems, RBAC, layered Java architecture, and concurrency control. Chapter 3 presents requirement analysis and a five-dimensional feasibility study. Chapter 4 details the system architecture, OOP class design, ID-range resolution, database ERD, and UI design. Chapter 5 documents the implementation, test results, security audit, and OOP mapping. Chapter 6 evaluates societal, environmental, ethical, and sustainability impacts. Chapter 7 concludes with limitations and future work.

---

# CHAPTER 2: LITERATURE REVIEW

## 2.1 Introduction

This chapter surveys foundational concepts and prior work across university course registration platforms, role-based identity management, enterprise Java OOP design, and transactional concurrency control, establishing the engineering context for CourseRegDIU.

## 2.2 Related Work on University Course Registration Systems

Academic registration systems manage high-stakes transactional workflows where eligibility rules, prerequisite/curriculum constraints, and limited seat capacities intersect. Traditional monolithic university portals often suffer from tight coupling between presentation templates and SQL queries, making rule updates brittle. Modern web architectures decouple a reactive frontend (e.g., Next.js/React) from a strongly typed REST backend (e.g., Spring Boot), allowing academic rules—such as distinguishing regular batch curriculum courses from retake enrollments—to live in a dedicated service layer.

## 2.3 Role-Based Access Control and Institutional Identity Management

University systems serve distinct user populations—students, faculty advisors, and registrar administrators—requiring strict Role-Based Access Control (RBAC) and resource ownership verification. Relying solely on client-supplied user IDs creates horizontal and vertical privilege escalation risks. Industry standards (RFC 7519 JWT, OAuth 2.0 / OpenID Connect) mandate server-side cryptographic verification of tokens (`aud`, `iss`, `exp`, `email_verified`) and server-derived principal identity (`SecurityUtils.requireCurrentUser()`), combined with live account-status checks so deactivated accounts cannot retain access until token expiration.

## 2.4 Object-Oriented Layered Architecture in Enterprise Java

Layered architecture (`Controller → Service → Repository → Entity`) paired with Domain-Driven Design (DDD) principles prevents business logic from leaking into HTTP handlers or UI components. By encapsulating state transitions inside aggregate roots (such as `Registration.approve()`, `Registration.reject()`, `Registration.withdrawToDraft()`), invalid state transitions are rejected by the domain model itself rather than scattered `if/else` checks.

## 2.5 Concurrency Control and Transactional Integrity

Seat allocation in course registration is a classic concurrent resource-contention problem: if two advisors approve applications for the last remaining seat in a section simultaneously without locking, over-enrollment occurs ("lost update" anomaly). Relational databases solve this via ACID transactions (`@Transactional`) combined with pessimistic row-level locking (`SELECT ... FOR UPDATE`, mapped in JPA via `@Lock(LockModeType.PESSIMISTIC_WRITE)`), ensuring serialized capacity checks and atomic counter updates.

## 2.6 Gap Analysis

Prior student/demo versions of registration systems typically omit:
1. Full administrative governance (batch-specific curricula, semester lifecycle, bulk Excel roster/course imports, authorized personal email exceptions).
2. Deterministic parsing and overlap detection for complex faculty advising ranges.
3. Live JWT revocation checks and strict Google ID token claim validation.
4. Theory/lab section pairing, timetable conflict detection, and pessimistic locking on section seat counters.

**CourseRegDIU** bridges all four gaps in a unified Java 21 + Spring Boot platform.

## 2.7 Scope of the Project

The project covers the complete backend replacement for **CourseRegDIU** across three roles (`STUDENT`, `ADVISOR`, `ADMIN`), an independent PostgreSQL 16 schema, and full integration with the existing Next.js 16 frontend. The original Supabase project (`supabase/`) is preserved untouched and is not connected to the Java application.

---

# CHAPTER 3: REQUIREMENT ANALYSIS AND FEASIBILITY STUDY

## 3.1 Introduction

Requirements were gathered by auditing the original Supabase SQL migrations, Next.js pages, and academic workflows of CourseRegDIU, ensuring complete functional parity in the new Java backend.

## 3.2 Feasibility Study

### 3.2.1 Technical Feasibility
The system uses mature, open-source LTS technologies: **Java 21**, **Spring Boot 3.4.3**, **PostgreSQL 16**, **Flyway**, **Next.js 16**, and **Docker Compose**. All dependencies are standard Maven/npm packages capable of running on commodity laptop hardware.

### 3.2.2 Economic Feasibility
All frameworks, databases, and build tools are free and open source. Deployment targets Railway or a single small container host, with Resend offering a free developer tier and an automatic log-only fallback when no API key is configured.

### 3.2.3 Operational Feasibility
Because the existing Next.js UI, layouts, and workflows remain unchanged, students, advisors, and administrators require zero retraining to use the migrated backend.

### 3.2.4 Schedule Feasibility
The conversion was structured into modular phases: domain modeling & database mapping, authentication & security, student/advisor workflows, admin panel restoration, legacy frontend cleanup, and automated verification—fitting cleanly within a single semester.

### 3.2.5 Legal and Ethical Feasibility
Passwords are never stored in plain text (hashed via BCrypt), password hashes are excluded from all DTOs, sensitive secrets (`JWT_SECRET`, `GOOGLE_CLIENT_ID`, database credentials) are environment-injected in production, and all critical mutations are recorded in `audit_logs` and `payment_clearance_audit`.

## 3.3 Requirement Collection and Analysis

Requirements were consolidated from the original 23 Supabase migrations and 34 Next.js routes into concrete functional and non-functional specifications.

## 3.4 Functional Requirements

**Table 3.1: Functional Requirements Summary**

| ID | Requirement |
|---|---|
| **FR-1** | Authenticate `STUDENT`, `ADVISOR`, and `ADMIN` users via BCrypt email/password and verified Google ID tokens (`aud`, `iss`, `exp`, `email_verified`). |
| **FR-2** | Enforce `@diu.edu.bd` domain restriction while permitting admin-authorized personal emails (`authorized_emails`) and immediate revocation. |
| **FR-3** | Support student onboarding with DIU ID format validation (`^\d{3}-\d{2}-\d{3,6}$`), department verification, and automatic advisor resolution. |
| **FR-4** | Parse multi-range, compact, unhyphenated, and `"All"` student ID rules with specificity (`individual > range > batch`) and cross-semester carryover. |
| **FR-5** | Allow students to browse batch-eligible and retake courses, select theory/lab sections, detect schedule conflicts, and submit/edit/withdraw registrations. |
| **FR-6** | Allow advisors to inspect assigned student applications, reassign pending sections, and approve/reject with remarks while updating section `enrolledCount`. |
| **FR-7** | Manage payment declarations and admin payment clearances with immutable `payment_clearance_audit` history. |
| **FR-8** | Provide complete Admin CRUD for admins, advisors, students, departments, batches, semesters, courses, sections, and bulk Excel imports. |
| **FR-9** | Dispatch HTML and plain-text registration/decision notifications via Resend (with safe dev fallback). |
| **FR-10** | Record paginated, filterable audit logs (`before_data`/`after_data`) and runtime system settings. |

## 3.5 Non-Functional Requirements

**Table 3.2: Non-Functional Requirements Summary**

| Attribute | Requirement |
|---|---|
| **Security** | BCrypt hashing, `HttpOnly` JWT cookies + Bearer auth, live active/revocation checks, role & ownership guards. |
| **Concurrency** | Pessimistic row-level locks (`PESSIMISTIC_WRITE`) on registration submission and advisor approval. |
| **Maintainability** | Strict layered separation (`Controller → Service → Repository → Entity`) and DTO isolation. |
| **Portability** | Independent PostgreSQL 16 schema managed by Flyway (`V1__init_schema.sql`) and Docker Compose. |
| **Reliability** | Centralized `@RestControllerAdvice` error handling without leaking stack traces; `@Transactional` rollback on errors. |

## 3.6 Use Case Overview

```mermaid
flowchart LR
    Student((Student))
    Advisor((Advisor))
    Admin((Admin))

    subgraph CourseRegDIU Platform
        UC1["Sign In (Password / Google OAuth)"]
        UC2["Complete Onboarding & Auto-Resolve Advisor"]
        UC3["Browse Batch Curriculum & Sections"]
        UC4["Submit / Edit / Withdraw Registration"]
        UC5["Review Queue & Approve/Reject Application"]
        UC6["Reassign Pending Section"]
        UC7["Manage Academic Entities & Imports"]
        UC8["Manage Payment Clearances & Authorized Emails"]
        UC9["Inspect Audit Logs & Settings"]
    end

    Student --> UC1
    Student --> UC2
    Student --> UC3
    Student --> UC4
    Advisor --> UC1
    Advisor --> UC5
    Advisor --> UC6
    Admin --> UC1
    Admin --> UC7
    Admin --> UC8
    Admin --> UC9
```
*Figure 3.1: Use Case Diagram of the CourseRegDIU Platform*

## 3.7 Academic Domain & Seeded Cohort Description

To enable immediate offline and academic demonstration without touching the production Supabase database, `DemoPasswordInitializer` seeds a self-contained cohort when `app.demo.seed-enabled=true`: 2 departments (`CSE`, `SWE`), 2 batches (`60`, `61`), 2 semesters (`Spring 2027` active, `Fall 2026`), 5 courses, 5 sections, 1 admin (`admin@diu.edu.bd`), 2 advisors (`rahman.cse@diu.edu.bd`, `farhana.cse@diu.edu.bd`), 3 students (`222-15-5001`, `222-15-5002`, `222-15-5003`), assignment rules, payment clearances, system settings, and an authorized personal email (`dr.rahman.ahmed@gmail.com`).

## 3.8 Registration & ID-Range Resolution Pipeline

```mermaid
flowchart TD
    A["Student Submits Onboarding / Registration"] --> B["Validate DTO & Active Status"]
    B --> C{"Onboarding?"}
    C -- Yes --> D["Validate Department & Unique DIU ID"]
    D --> E["Resolve Advisor: Individual > Range > Batch > Carryover"]
    C -- No --> F["Check BatchSemesterCourse Eligibility for General Courses"]
    F --> G["Validate Theory/Lab Section Pairing & Schedule Overlaps"]
    G --> H["Acquire PESSIMISTIC_WRITE Lock on Registration"]
    H --> I["Save PENDING_ADVISOR & Send Resend Email + Audit Log"]
```
*Figure 3.2: Student Registration & Advisor Resolution Pipeline*

## 3.9 Design Requirements Derived from the Feasibility Study

1. **Structural Database Safety:** Production uses `spring.jpa.hibernate.ddl-auto=validate` paired with Flyway (`V1__init_schema.sql`), preventing Hibernate from mutating schema implicitly.
2. **Environment-Driven Secrets:** `application.yml` enforces `${JWT_SECRET}` without hardcoded production fallbacks, and `application-prod.yml` disables demo seeding and mock Google login.

---

# CHAPTER 4: DESIGN SPECIFICATION

## 4.1 Introduction

This chapter presents the three-tier architecture, OOP class hierarchy, transactional locking strategy, database entity-relationship model, and frontend integration design.

## 4.2 System Architecture

**Table 4.1: Service & Infrastructure Topology**

| Layer | Technology | Responsibility |
|---|---|---|
| **Frontend** | Next.js 16, React 19, TypeScript, Tailwind CSS | 34 routes (Student, Advisor, 12 Admin pages, Login, Onboarding) communicating via `src/lib/api/*` and BFF Server Actions. |
| **Backend API** | Java 21, Spring Boot 3.4.3, Spring Security, JPA | Authentication, authorization, business rules, Resend email dispatch, audit logging, and REST endpoints. |
| **Database** | PostgreSQL 16 (Flyway `V1__init_schema.sql`) | Independent 19-table relational schema; H2 `MODE=PostgreSQL` used for local/test profiles. |

```mermaid
flowchart LR
    Browser["Browser (Student / Advisor / Admin)"] --> Next["Next.js 16 Frontend (Port 3000)"]
    Next -- "REST / JSON (Bearer JWT + HttpOnly Cookie)" --> SB["Spring Boot 3.4.3 Backend (Port 8080)"]
    SB -- "Spring Data JPA / Hibernate" --> PG[("PostgreSQL 16 (Flyway V1)")]
    SB -- "HTTPS / REST" --> Resend["Resend Email API"]
    SB -- "Token Verification" --> Google["Google TokenInfo API"]
```
*Figure 4.1: High-Level System Architecture*

### 4.2.1 Registration & Review Sequence Flow

```mermaid
sequenceDiagram
    participant S as Student (Next.js)
    participant A as Advisor (Next.js)
    participant API as Spring Boot REST API
    participant DB as PostgreSQL 16

    S->>API: POST /api/student/applications (JWT)
    API->>DB: Lock Registration (FOR UPDATE) & Validate Eligibility/Pairing/Schedule
    DB-->>API: Saved (PENDING_ADVISOR)
    API-->>S: 201 Created + Email Notification
    A->>API: PATCH /api/advisor/applications/{id}/approve (JWT)
    API->>DB: Lock Registration & Sections (FOR UPDATE)
    API->>API: Verify Ownership & enrolledCount < capacity
    API->>DB: Increment Section.enrolledCount & Update Status=APPROVED
    DB-->>API: Committed
    API-->>A: 200 OK + Decision Email Notification
```
*Figure 4.2: Registration Submission & Advisor Approval Sequence Diagram*

## 4.3 Object-Oriented & Domain Model Design

### 4.3.1 Encapsulation, Inheritance, Abstraction, and Polymorphism
- **Inheritance:** `BaseUser` (`@Inheritance(strategy = InheritanceType.JOINED)`) defines shared identity, email normalization, password hash, role, and `isActiveForLogin()`. `Student`, `Advisor`, and `Admin` extend `BaseUser` and override `isActiveForLogin()`.
- **Encapsulation:** Entity fields are `private`; mutations occur only through domain methods such as `Registration.submitForReview(...)`, `Registration.approve(...)`, `Registration.reject(...)`, `Registration.withdrawToDraft()`, and `Section.incrementEnrolledCount()`.
- **Abstraction & Polymorphism:** Controllers depend on service interfaces (`AuthenticationService`, `RegistrationService`, `ApplicationReviewService`, `StudentService`, `AdvisorService`, `CourseService`, `AdminService`). `DashboardProvider` (`supports(UserRole)` / `buildDashboard(UUID)`) and `OwnableResource` / `StatusTransitionable` demonstrate interface-based polymorphism.

### 4.3.2 Transaction Boundaries, Locking, and Capacity Control
`RegistrationServiceImpl.submitApplication` and `ApplicationReviewServiceImpl.approveApplication` execute inside `@Transactional` boundaries. `SectionRepository.findAllByIdInForUpdate` acquires deterministic `PESSIMISTIC_WRITE` locks ordered by `section.id` to prevent deadlocks and lost updates when updating `Section.enrolledCount`.

### 4.3.3 Object-Oriented Class Diagram

```mermaid
classDiagram
    class BaseUser {
        -UUID id
        -String fullName
        -String email
        -String passwordHash
        -UserRole role
        +isActiveForLogin() boolean
    }
    class Student {
        -String studentId
        -String batch
        -BigDecimal cgpa
        +completeOnboarding()
        +assignAdvisor(Advisor)
    }
    class Advisor {
        -String facultyId
        -String designation
        -boolean active
        +isActiveForLogin() boolean
    }
    class Admin {
        -String adminCode
        -String title
        -boolean active
        +isActiveForLogin() boolean
    }
    class Registration {
        -UUID id
        -ApplicationStatus status
        -boolean paymentCleared
        +submitForReview()
        +approve(String notes)
        +reject(String notes)
        +withdrawToDraft()
    }
    class RegistrationItem {
        -UUID id
        -CourseType courseType
        +reassignSection(Section)
    }
    class Section {
        -UUID id
        -String sectionName
        -Integer capacity
        -Integer enrolledCount
        -String sectionType
        +hasCapacityForApproval() boolean
        +incrementEnrolledCount()
        +decrementEnrolledCount()
    }
    BaseUser <|-- Student
    BaseUser <|-- Advisor
    BaseUser <|-- Admin
    Student "1" --> "0..*" Registration
    Advisor "0..1" --> "0..*" Student
    Registration "1" *-- "1..*" RegistrationItem
    RegistrationItem "0..*" --> "0..1" Section
    Section "0..*" --> "0..1" Section : parentSection
```
*Figure 4.3: OOP Class Diagram of the CourseRegDIU Domain Layer*

### 4.3.4 Student ID Range Parsing & Advisor Resolution Flow

```mermaid
flowchart TD
    R["Raw Expression (e.g. '242-15-001 - 242-15-010, 262-15-001-262-15-010' or 'All')"] --> N["Normalize Unicode Dashes"]
    N --> A{"'All' / 'All Students'?"}
    A -- Yes --> All["allInBatch = true (Rank 3)"]
    A -- No --> Split["Split by , ; & newline"]
    Split --> Match{"Range or Individual ID?"}
    Match -- Range --> Seg["Parse Hyphenated / Compact / Unhyphenated RangeSegment (Rank 2)"]
    Match -- Individual --> Ind["Validate DIU ID & Add to individualIds (Rank 1)"]
    Seg --> Overlap["doRulesOverlap() Check on Rule Creation"]
```
*Figure 4.4: Student ID Range Parsing & Specificity Resolution Flow*

## 4.4 Database Design

```mermaid
erDiagram
    users ||--o| students : extends
    users ||--o| advisors : extends
    users ||--o| admins : extends
    advisors ||--o{ students : advises
    advisors ||--o{ advisor_assignment_rules : has
    semesters ||--o{ advisor_assignment_rules : scopes
    courses ||--o{ sections : offers
    semesters ||--o{ sections : schedules
    sections ||--o{ sections : parent_lab_pair
    semesters ||--o{ batch_semester_courses : configures
    courses ||--o{ batch_semester_courses : included_in
    students ||--o{ registrations : submits
    semesters ||--o{ registrations : for_term
    registrations ||--|{ registration_items : contains
    courses ||--o{ registration_items : references
    sections ||--o{ registration_items : selects
    students ||--o{ payment_clearances : has
    students ||--o{ payment_clearance_audit : tracks
    users ||--o{ authorized_emails : owns
```
*Figure 4.5: Entity-Relationship Diagram of the Independent PostgreSQL Database*

## 4.5 Interface Design

The existing Next.js 16 interface is preserved and organized by role:
- **Authentication & Onboarding:** `/login` (Google Sign-In + Email/Password), `/onboarding` (DIU ID, batch, advisor resolution).
- **Student Workspace:** `/dashboard`, `/courses` (batch-eligible + retake catalog), `/registration`, `/schedule`, `/student/tracking`, `/student/history`, `/student/profile`.
- **Advisor Workspace:** `/advisor`, `/advisor/queue`, `/advisor/review/[id]`, `/advisor/students`, `/advisor/history`, `/advisor/profile`.
- **Admin Workspace (12 Pages):** `/admin`, `/admin/advisors`, `/admin/assignments`, `/admin/audit`, `/admin/batches`, `/admin/curriculum`, `/admin/emails`, `/admin/import`, `/admin/payments`, `/admin/registrations`, `/admin/semesters`, `/admin/settings`.

---

# CHAPTER 5: IMPLEMENTATION AND RESULT

## 5.1 Introduction

This chapter summarizes the implementation tools, security/persistence setup, seeded demo records, automated test results, remediation verification, and OOP class mapping.

## 5.2 Implementation Environment and Tools

**Table 5.1: Implementation Environment and Tools**

| Layer | Technology |
|---|---|
| **Backend Language & Framework** | Java 21, Spring Boot 3.4.3, Spring Web, Spring Security, Spring Validation |
| **Persistence & Migrations** | Spring Data JPA, Hibernate ORM 6.6.8, PostgreSQL 16 Driver, Flyway 10.20.1, H2 (Test/Local) |
| **Security & Auth** | JJWT 0.12.6 (HS256), BCryptPasswordEncoder, Google TokenInfo verification, `HttpOnly` cookies |
| **Frontend** | Next.js 16.4.6 (Turbopack), React 19, TypeScript, Tailwind CSS, ExcelJS (workbook parsing) |
| **Build & Testing** | Maven Wrapper (`mvnw.cmd`), JUnit 5, Spring MockMvc, Mockito, AssertJ, npm |

## 5.3 Security & Persistence Configuration

**Table 5.2: Security & Database Configuration Summary**

| Profile / Setting | Value & Purpose |
|---|---|
| `application.yml` | Requires `${JWT_SECRET}`, disables `allow-mock-google`, defaults `seed-enabled=false`. |
| `application-prod.yml` | Targets PostgreSQL 16, `hibernate.ddl-auto=validate`, `spring.flyway.enabled=true` (`V1__init_schema.sql`). |
| `application-local.yml` | Uses H2 `MODE=PostgreSQL` with `seed-enabled=true` for offline classroom/IDE execution. |
| `application-test.yml` | Dedicated test profile with isolated JWT secret and `allow-mock-google=true` for MockMvc tests. |

## 5.4 Seeded Demo Cohort & Academic Data

**Table 5.3: Seeded Demo Cohort & Academic Records (`DemoPasswordInitializer`, default password `DiuDemo@2026`)**

| Entity | Seeded Records |
|---|---|
| **Admin** | `admin@diu.edu.bd` (`ADM-001`) |
| **Advisors** | `rahman.cse@diu.edu.bd` (`FAC-CSE-014`), `farhana.cse@diu.edu.bd` (`FAC-CSE-021`) |
| **Students** | `siyam222-15-5001@diu.edu.bd` (`222-15-5001`), `nusrat222-15-5002@diu.edu.bd` (`222-15-5002`), `222-15-5003` |
| **Authorized Email** | `dr.rahman.ahmed@gmail.com` (`advisor_authorized`, linked to `rahman.cse@diu.edu.bd`) |
| **Academic Data** | 2 Departments (`CSE`, `SWE`), 2 Batches (`60`, `61`), 2 Semesters (`Spring 2027` active, `Fall 2026`), 5 Courses, 5 Sections |

## 5.5 Automated Testing Strategy

Three test suites verify domain logic, security, and end-to-end REST workflows:
1. `RegistrationDomainUnitTest`: Verifies domain state-machine transitions (`DRAFT → PENDING_ADVISOR → APPROVED / REJECTED`).
2. `CourseRegDiuIntegrationTest`: Verifies student submission, pending application editing, cross-student (`403`) & cross-advisor (`403`) isolation, withdrawal, rejection, approval, post-approval duplicate block (`409`), admin CRUD, Google login, and student onboarding.
3. `RemediationVerificationTest`: Verifies multi-range/compact/unhyphenated `StudentIdRangeParser` + overlap detection + specificity ranking, Google invalid token rejection (`401`), authorized personal email login & immediate JWT revocation upon toggle, theory/lab section pairing, schedule conflict rejection (`400`), `Section.enrolledCount` increment on approval & decrement on admin deletion, and DIU default `25` lab capacity.

## 5.6 Verification & Build Results

**Table 5.4: Automated Backend & Frontend Verification Results**

| Check | Command | Observed Result |
|---|---|---|
| **Backend Build & Tests** | `.\mvnw.cmd clean package` | `BUILD SUCCESS` — 115 Java source files compiled; **8/8 tests passed** (`0` failures, `0` errors, `0` skipped) on H2 `MODE=PostgreSQL`. |
| **Frontend Production Build** | `npm run build` | Exit code `0` — Next.js 16.4.6 (Turbopack) and TypeScript passed across all **34 routes**. |
| **Live PostgreSQL 16** | `docker compose up -d` | **Not executed in this environment** (Docker and `psql` are not installed on this Windows host). |

## 5.7 Security & Capacity Audit Results

**Table 5.5: Security & Data Integrity Remediation Audit**

| Audited Area | Defect Identified in Initial Audit | Verified Remediation |
|---|---|---|
| **Google OAuth** | `tokeninfo` checked `email != null` only | Validates `aud`, `iss`, `exp`, `email_verified`; `GoogleSignInButton` added. |
| **Section Capacity** | `enrolledCount` never incremented; `<=` off-by-one | Strict `< capacity` check; transactional increment/decrement on approve/delete. |
| **Revocation** | JWT filter trusted claims without DB status check | `JwtAuthenticationFilter` verifies live `BaseUser.isActiveForLogin()` & `AuthorizedEmail.isActive()`. |
| **Production Safety** | `ddl-auto=update`, `seed-enabled=true`, fallback secret | `ddl-auto=validate` + Flyway `V1__init_schema.sql`, `seed-enabled=false`, required `${JWT_SECRET}`. |

## 5.8 OOP Concepts Implementation Matrix

**Table 5.6: OOP Concepts Mapping to Java Classes**

| OOP Concept | Implementation in CourseRegDIU |
|---|---|
| **Encapsulation** | Private fields & domain-guarded mutators in `Registration`, `Section`, `BaseUser`, `Student`, `Advisor`, `Admin`. |
| **Abstraction** | Service interfaces (`AuthenticationService`, `RegistrationService`, `ApplicationReviewService`, `AdminService`, `CourseService`, `StudentService`, `AdvisorService`). |
| **Inheritance** | `@Inheritance(strategy = InheritanceType.JOINED)` hierarchy: `BaseUser` → `Student`, `Advisor`, `Admin`. |
| **Polymorphism** | `isActiveForLogin()` overridden across user subclasses; `DashboardProvider` & Spring DI service implementations. |
| **Composition** | `Registration` composes `List<RegistrationItem>`; `Student` composes `Advisor`; services compose repositories, `AuditLogService`, `EmailNotificationService`, and `StudentIdRangeParser`. |
| **Exception Handling** | `ResourceNotFoundException`, `InvalidCredentialsException`, `UnauthorizedAccessException`, `DuplicateApplicationException`, `InvalidApplicationStateException`, `BusinessValidationException` handled by `GlobalExceptionHandler` (`@RestControllerAdvice`). |
| **Collections & Enums** | `List`, `Set`, `Map`, `EnumSet` (`ApplicationStatus.STUDENT_TRANSITIONS`, `ADVISOR_TRANSITIONS`), `UserRole`, `ApplicationStatus`, `CourseType`, `PaymentStatus`, `SemesterSeason`. |
| **Transactions** | `@Transactional` & `PESSIMISTIC_WRITE` locks on registration submission, approval, rejection, and admin mutations. |

## 5.9 Application Interface & Workflow Views

Representative screenshots captured from the live CourseRegDIU deployment (**https://courseregdiu.asf.run/**) using the demonstration accounts (`teststudent@diu.edu.bd` / `teststudent` and `testadvisor@diu.edu.bd` / `testadvisor`), cleanly cropped to the application viewport, are presented below.

![Figure 5.1: Student Dashboard Overview](docs/report_screenshots/fig5_1_student_dashboard.png)  
*Figure 5.1: Student Dashboard Overview (`/dashboard`) showing tuition clearance status, registration progress tracker, and assigned academic advisor.*

![Figure 5.2: Student Section and Lab Subgroup Selection](docs/report_screenshots/fig5_2_section_lab_selection.png)  
*Figure 5.2: Student Section & Lab Subgroup Selection (`/courses`) showing previous/desired section cohort selection and DIU 25-seat lab subgroup pairing (`Lab D1` / `Lab D2`).*

![Figure 5.3: Student Course Registration Workspace](docs/report_screenshots/fig5_3_course_registration_workspace.png)  
*Figure 5.3: Student Course Registration Workspace (`/courses`) showing batch-configured courses, General/Retake classification, seat availability, and live Registration Summary.*

![Figure 5.4: Advisor Portal Dashboard](docs/report_screenshots/fig5_4_advisor_dashboard.png)  
*Figure 5.4: Advisor Portal Dashboard (`/advisor`) showing pending, in-progress, approved, and not-applied cohort counts.*

![Figure 5.5: Advisor Assigned Students Roster](docs/report_screenshots/fig5_5_advisor_students_roster.png)  
*Figure 5.5: Advisor Assigned Students Roster (`/advisor/students`) displaying assigned advisees, batch/department metadata, contact details, and CSV export.*

---

# CHAPTER 6: IMPACT ON SOCIETY, ENVIRONMENT AND SUSTAINABILITY

## 6.1 Impact on Society

CourseRegDIU digitizes and enforces transparent academic advising at Daffodil International University. Automated ID-range assignment, clear payment status tracking, and structured advisor remarks reduce manual paperwork delays, prevent seating over-allocation, and give students real-time visibility into their registration status.

## 6.2 Impact on Environment

Replacing paper-based advising forms and physical queue sheets with a digital workflow reduces paper consumption and unnecessary student travel. Furthermore, the lightweight Spring Boot + PostgreSQL stack runs efficiently on a single modest container instance without GPU or high-energy cluster requirements.

## 6.3 Ethical Considerations

All user passwords are salted and hashed with BCrypt, password hashes are excluded from API DTOs, student IDs and advisor assignments are server-verified to prevent unauthorized tampering, and every sensitive administrative or advising action is logged in `audit_logs` and `payment_clearance_audit` for accountability.

## 6.4 Sustainability Plan

The project maintains long-term sustainability through: (1) Flyway versioned migrations (`V1__init_schema.sql`) paired with `ddl-auto=validate` so schema evolution is deterministic; (2) automated JUnit 5 integration tests (`CourseRegDiuIntegrationTest`, `RemediationVerificationTest`) guarding core security and capacity invariants; and (3) clean separation between the Next.js UI and Spring Boot REST API, enabling independent deployment and future feature expansion.

---

# CHAPTER 7: CONCLUSION AND FUTURE WORK

## 7.1 Summary of the Study

This project successfully converted the **CourseRegDIU** backend into an independent **Java 21 + Spring Boot 3.4.3** application backed by a standalone **PostgreSQL 16** schema, while preserving and integrating the existing **Next.js 16** frontend across Student, Advisor, and all 12 Admin workflows. Every core OOP principle was applied authentically in the domain and service layers, and critical security, concurrency, and business-rule gaps were identified and resolved.

## 7.2 Limitations

1. **Live PostgreSQL 16 Execution Pending:** Docker and `psql` were unavailable in the local Windows build environment; therefore, automated backend tests (`8/8`) executed against H2 in `MODE=PostgreSQL` rather than a live PostgreSQL 16 container.
2. **Legacy Unused Files:** Dormant reference files in `src/lib/supabase/*` and `supabase/` remain in the repository for reference and are not invoked by active workflows.
3. **Advisor Queue Prev/Next Metadata:** `RegistrationApplicationResponse` does not yet compute `prevRegistrationId` / `nextRegistrationId` cursor links directly in the detail DTO.

## 7.3 Future Work

1. Execute the full integration test suite against a live **PostgreSQL 16** instance using Testcontainers or Docker Compose (`SPRING_PROFILES_ACTIVE=prod`).
2. Add end-to-end browser tests (Playwright) covering Student, Advisor, and Admin journeys against the running Spring Boot + Next.js stack.
3. Add prerequisite-chain enforcement during registration submission and automated waitlist support when sections reach capacity.
4. Remove dormant `src/lib/supabase/*` files once final Supabase archival sign-off is complete.

## 7.4 Conclusion

**CourseRegDIU** demonstrates that an existing full-stack Next.js university application can be cleanly re-engineered onto a **Java 21 + Spring Boot** object-oriented backend with an **independent PostgreSQL 16** schema—achieving strict security, transactional capacity safety, and complete academic administration parity without sacrificing the original user experience.

---

# REFERENCES

1. Spring Boot Reference Documentation, VMware Tanzu / Broadcom, https://docs.spring.io/spring-boot/
2. Spring Security Reference Documentation, https://docs.spring.io/spring-security/reference/
3. Hibernate ORM 6.6 User Guide, Red Hat, https://hibernate.org/orm/documentation/
4. Flyway Database Migrations Documentation, Redgate, https://documentation.redgate.com/fd
5. PostgreSQL 16 Documentation, The PostgreSQL Global Development Group, https://www.postgresql.org/docs/16/
6. Next.js Documentation, Vercel Inc., https://nextjs.org/docs
7. M. Jones, J. Bradley, N. Sakimura, "JSON Web Token (JWT)," IETF RFC 7519, 2015.
8. R. C. Martin, *Clean Architecture: A Craftsman's Guide to Software Structure and Design*, Prentice Hall, 2017.

---

# APPENDIX

## Appendix A: Domain Enums & State Transitions
- **`UserRole`**: `STUDENT`, `ADVISOR`, `ADMIN`
- **`ApplicationStatus`**: `DRAFT`, `PENDING_ADVISOR`, `APPROVED`, `REJECTED`
  - Student transitions: `DRAFT → PENDING_ADVISOR`, `PENDING_ADVISOR → PENDING_ADVISOR | DRAFT`, `REJECTED → PENDING_ADVISOR | DRAFT`
  - Advisor transitions: `PENDING_ADVISOR → APPROVED | REJECTED`
- **`CourseType`**: `GENERAL`, `RETAKE`
- **`PaymentStatus`**: `AWAITING_VERIFICATION`, `CLEARED`, `NOT_CLEARED`
- **`SemesterSeason`**: `SPRING`, `SUMMER`, `FALL`

## Appendix B: Spring Boot REST API Endpoints
- **Auth (`/api/auth`)**: `POST /login`, `POST /google`, `POST /logout`, `GET /me`
- **Student (`/api/student`)**: `GET /dashboard`, `GET /profile`, `PATCH /profile/phone`, `POST /onboarding`, `GET /applications`, `GET /applications/{id}`, `POST /applications`, `POST /applications/{id}/withdraw`
- **Advisor (`/api/advisor`)**: `GET /dashboard`, `GET /applications`, `GET /applications/{id}`, `PATCH /applications/{id}/approve`, `PATCH /applications/{id}/reject`, `PATCH /applications/{id}/sections`, `GET /students`, `GET /profile`, `PATCH /profile`
- **Courses & Settings**: `GET /api/courses`, `GET /api/courses/semesters`, `GET /api/courses/{id}`, `GET /api/settings/public`, `GET /api/admin/settings`, `PATCH /api/admin/settings`
- **Admin (`/api/admin`)**: `/dashboard`, `/audit`, `/audit/paged`, `/admins`, `/advisors`, `/students`, `/assignments/reassign`, `/assignments/rules`, `/import/roster`, `/departments`, `/semesters`, `/semesters/{id}/activate`, `/semesters/{id}/archive`, `/semesters/advance`, `/batches`, `/batch-courses`, `/semester-courses`, `/specialization-offerings`, `/courses`, `/courses/import`, `/sections`, `/payments`, `/payments/audit`, `/registrations`, `/emails`

## Appendix C: PostgreSQL Schema Summary (`V1__init_schema.sql`)
19 tables: `users`, `admins`, `advisors`, `students`, `departments`, `batches`, `semesters`, `courses`, `sections`, `batch_semester_courses`, `semester_courses`, `specialization_offerings`, `advisor_assignment_rules`, `authorized_emails`, `payment_clearances`, `payment_clearance_audit`, `registrations`, `registration_items`, `audit_logs`, and `system_settings`.

## Appendix D: Reproduction & Run Commands
```powershell
# 1. Start PostgreSQL 16 (Docker host)
cd "f:\oop project\courseregdiu\backend"
docker compose up -d

# 2. Run Backend Tests & Build JAR
.\mvnw.cmd clean package

# 3. Run Spring Boot Backend (Production PostgreSQL profile)
$env:SPRING_PROFILES_ACTIVE="prod"
$env:JWT_SECRET="replace-with-secure-256-bit-random-secret"
.\mvnw.cmd spring-boot:run

# 4. Build & Run Next.js Frontend
cd "f:\oop project\courseregdiu"
npm run build
npm run dev
```

## Appendix E: Project Repository and Live Deployment
- **GitHub Repository:** https://github.com/siaym/courseregdiu-java-springboot
- **Live Site:** https://courseregdiu.asf.run/
