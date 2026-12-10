# CourseRegDIU — Java 21 + Spring Boot Backend & Next.js Frontend

CourseRegDIU is a university Object-Oriented Programming (OOP) course project converting the DIU Course Registration & Advising platform backend to **Java 21 + Spring Boot 3.x**, while retaining the existing **Next.js 16** frontend UI and **PostgreSQL** schema.

## Architecture
- **Backend (`backend/`)**: Java 21, Spring Boot 3.4.3, Spring Web, Spring Data JPA, Spring Validation, Spring Security (BCrypt + Stateless JWT), PostgreSQL + H2 (local/test).
- **Frontend (`src/`)**: Next.js 16 (App Router) + React 19 + TypeScript 5 + Tailwind CSS 4 communicating with the Spring Boot REST API (`src/lib/api/**`).

## Documentation Index
- [PROJECT_ANALYSIS.md](./PROJECT_ANALYSIS.md) — Existing project analysis & scope
- [EXISTING_ARCHITECTURE.md](./EXISTING_ARCHITECTURE.md) — Previous Supabase/Next.js architecture
- [JAVA_CONVERSION_PLAN.md](./JAVA_CONVERSION_PLAN.md) — Backend conversion plan & API design
- [DATABASE_COMPATIBILITY.md](./DATABASE_COMPATIBILITY.md) — PostgreSQL schema compatibility & credential table
- [OOP_CONCEPTS.md](./OOP_CONCEPTS.md) — OOP principles with actual Java class references
- [JAVA_ARCHITECTURE.md](./JAVA_ARCHITECTURE.md) — Layered Spring Boot architecture
- [API_DOCUMENTATION.md](./API_DOCUMENTATION.md) — REST API reference
- [DATABASE_MAPPING.md](./DATABASE_MAPPING.md) — PostgreSQL-to-JPA entity mapping
- [SETUP_GUIDE.md](./SETUP_GUIDE.md) — How to run backend, frontend, and tests
- [PROJECT_DEMO_GUIDE.md](./PROJECT_DEMO_GUIDE.md) — Demo credentials & walkthrough
