# PROJECT DEMO GUIDE — CourseRegDIU

## 1. Seeded Demo Credentials
- **Student 1** (Advisor: Dr. Rahman Ahmed): `siyam222-15-5001@diu.edu.bd` / `DiuDemo@2026`
- **Student 2** (Advisor: Dr. Rahman Ahmed): `nusrat222-15-5002@diu.edu.bd` / `DiuDemo@2026`
- **Student 3** (Advisor: Prof. Farhana Yasmin): `tanvir222-15-5003@diu.edu.bd` / `DiuDemo@2026`
- **Advisor 1**: `rahman.cse@diu.edu.bd` / `DiuDemo@2026`
- **Advisor 2**: `farhana.cse@diu.edu.bd` / `DiuDemo@2026`

---

## 2. Student Workflow Walkthrough
1. Navigate to `http://localhost:3000/login` and sign in as Student 1 (`siyam222-15-5001@diu.edu.bd`).
2. View **Student Dashboard** (`/dashboard`): Spring 2027 active semester, assigned advisor (Dr. Rahman Ahmed), and current registration status.
3. Open **Courses & Registration** (`/courses`):
   - Enter Previous Section (`60_A`) and Desired Section (`60_A`).
   - Select General and/or Retake courses.
   - Declare payment status and submit.
4. Open **Application Tracking** (`/student/tracking`): verify status is `pending_advisor`.

---

## 3. Advisor Workflow Walkthrough
1. Sign out and sign in as Advisor 1 (`rahman.cse@diu.edu.bd`).
2. View **Advisor Dashboard** (`/advisor`) and **Application Center** (`/advisor/queue`).
3. Open Student 1's pending application (`/advisor/review/[id]`).
4. Click **Approve** or **Reject** (with optional notes). *(Advisor 2 `farhana.cse@diu.edu.bd` cannot access Student 1's application — returns `403 Forbidden`.)*
5. Sign back in as Student 1 and verify the updated status (`approved` or `rejected`) and advisor feedback on `/student/tracking` and `/dashboard`.
