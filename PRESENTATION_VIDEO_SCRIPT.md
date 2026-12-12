# CourseRegDIU — 3.5-Minute Project Presentation Video Script

**Target Duration:** ~3 minutes 30 seconds (fits comfortably within 3–4 minutes at a natural pace of ~140 words/min)  
**Speakers:** Syful Islam Siyam (`252-15-321`) & Nabila Razia Neha (`252-15-440`)  
**Slides:** `CourseRegDIU_Presentation_Slides.pdf` (9 slides)

---

## Slide 1 — Title & Introduction (0:00 – 0:25 | ~55 words)
**[On screen: Slide 1]**  
> "Assalamu Alaikum and greetings to our respected supervisor Z N M Zarif Mahmud sir. I am Syful Islam Siyam, along with my teammate Nabila Razia Neha, presenting our CSE222 Object-Oriented Programming Lab project: **CourseRegDIU**—a university course registration, advising, and academic administration platform built with **Java 21, Spring Boot, PostgreSQL, and Next.js**."

---

## Slide 2 — Architecture & Tech Stack (0:25 – 0:50 | ~55 words)
**[On screen: Slide 2]**  
> "Originally, CourseRegDIU's backend logic was scattered across Next.js Server Actions and Supabase. We re-engineered the entire backend into a clean, three-tier **Java 21 + Spring Boot 3.4.3** REST API backed by an independent **19-table PostgreSQL 16** database managed by Flyway, while preserving all **34 routes** of the existing Next.js 16 frontend."

---

## Slide 3 — Authentication & Security (0:50 – 1:15 | ~55 words)
**[On screen: Slide 3]**  
> "For security, the platform supports both **BCrypt email/password login** and **Google Sign-In**, where the backend verifies Google ID token claims (`aud`, `iss`, `exp`, and `email_verified`). It enforces `@diu.edu.bd` domain rules with admin-approved personal email exceptions, and our `JwtAuthenticationFilter` checks live account status on every request for immediate revocation."

---

## Slide 4 — Student Portal Features (1:15 – 1:45 | ~65 words)
**[On screen: Slide 4 — optionally show `/dashboard` and `/courses`]**  
> "On the **Student Portal**, students complete onboarding with DIU ID validation and automatic advisor assignment. From their dashboard, they see tuition clearance status and their assigned advisor. Inside the registration workspace, batch-eligible and retake courses load automatically, with **previous and desired section** selection, **25-seat lab subgroup pairing**, **schedule conflict detection**, and full support for submitting, editing, or withdrawing applications."

---

## Slide 5 — Advisor Portal Features (1:45 – 2:10 | ~55 words)
**[On screen: Slide 5 — optionally show `/advisor`]**  
> "On the **Advisor Portal**, faculty advisors view live pending, approved, and not-applied counts, inspect only their assigned advisees' applications, reassign pending sections if needed, and approve or reject slips with remarks. Approvals increment section seat counts atomically and send formatted **Resend** email notifications, while rejected slips remain stored with remarks."

---

## Slide 6 — Admin Panel Features (2:10 – 2:35 | ~55 words)
**[On screen: Slide 6]**  
> "We also restored all **12 Admin views**—managing departments, batches, semesters, curriculum offerings, theory and lab sections, bulk Excel imports for courses and advisor rosters, payment clearance with immutable audit history, authorized emails, system settings, and our `StudentIdRangeParser`, which resolves individual IDs, multi-ranges, and batch-wide advising rules."

---

## Slide 7 — Java's 4 Pillars of OOP (2:35 – 3:10 | ~75 words)
**[On screen: Slide 7]**  
> "Every feature is powered by Java's **four OOP pillars**, organized in `oop-pillars-showcase/`:
> 1. **Encapsulation:** `Registration` and `Section` keep state private and enforce valid transitions and `enrolledCount < capacity`.
> 2. **Inheritance:** `BaseUser` uses `JOINED` inheritance for `Student`, `Advisor`, and `Admin`, alongside our custom exception hierarchy.
> 3. **Abstraction:** Service interfaces like `RegistrationService` hide locking and eligibility rules from controllers.
> 4. **Polymorphism:** `HealthAndDashboardController` dispatches `DashboardProvider` dynamically by role, and `BaseUser.isActiveForLogin()` is overridden across subclasses."

---

## Slide 8 — Concurrency & Verification (3:10 – 3:30 | ~45 words)
**[On screen: Slide 8]**  
> "To prevent over-enrollment under concurrent approvals, `SectionRepository` acquires deterministic `PESSIMISTIC_WRITE` row locks inside `@Transactional` boundaries. Our Maven build compiles 115 Java files with **8 out of 8 tests passing**, and `npm run build` passes cleanly across all 34 Next.js routes."

---

## Slide 9 — Closing & Google Drive Link (3:30 – 3:45 | ~35 words)
**[On screen: Slide 9 — point to the clickable Google Drive link]**  
> "All project files—including our source code, OOP showcase, report PDF, and demo materials—are linked directly on this slide's **Google Drive folder** and GitHub repository. Thank you for watching, and we welcome your questions!"
