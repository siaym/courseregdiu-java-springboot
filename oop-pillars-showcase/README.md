# CourseRegDIU — Java 4 Pillars of OOP Showcase

This folder organizes the **live Java 21 + Spring Boot 3.4.3** backend code by the **four pillars of Object-Oriented Programming** so you can demonstrate each concept and the exact website feature it powers during your project presentation.

> **Note:** These `.java` files are exact copies of the active production classes in `backend/src/main/java/com/courseregdiu/`. Each subfolder's `README.md` maps every class and method to the exact website workflow.

---

## Quick Presentation Guide

| Folder | OOP Pillar | Website Functionality Powered | Key Files to Open |
| :--- | :--- | :--- | :--- |
| `1-Encapsulation/` | **Encapsulation** | Email normalization, registration state-machine protection (`DRAFT -> PENDING_ADVISOR -> APPROVED/REJECTED`), and strict section seat capacity (`enrolledCount < capacity`) | `BaseUser.java`, `Registration.java`, `Section.java` |
| `2-Inheritance/` | **Inheritance** | Shared institutional user model (`BaseUser -> Student, Advisor, Admin`) mapped to PostgreSQL `JOINED` tables + centralized custom exception hierarchy | `BaseUser.java`, `Student.java`, `Advisor.java`, `Admin.java`, `GlobalExceptionHandler.java` |
| `3-Abstraction/` | **Abstraction** | Hiding complex registration rules (batch eligibility, theory/lab pairing, schedule conflict checks, pessimistic locking) and auth behind clean interfaces | `RegistrationService.java`, `RegistrationServiceImpl.java`, `AuthenticationService.java`, `OwnableResource.java` |
| `4-Polymorphism/` | **Polymorphism** | Dynamic role-based dashboard dispatch (`GET /api/dashboard` for Student vs Advisor) and polymorphic `isActiveForLogin()` checks in JWT security | `DashboardProvider.java`, `HealthAndDashboardController.java`, `StudentServiceImpl.java`, `AdvisorServiceImpl.java`, `JwtAuthenticationFilter.java` |
