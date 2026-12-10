# API DOCUMENTATION — CourseRegDIU Spring Boot REST API

Base URL: `http://localhost:8080` (configurable via `NEXT_PUBLIC_API_BASE_URL`)

All responses use a consistent JSON envelope:
- **Success**: `{ "success": true, "message": "...", "data": ..., "timestamp": "..." }`
- **Error**: `{ "success": false, "status": 4xx, "error": "...", "message": "...", "fieldErrors": {}, "timestamp": "..." }`

---

## 1. Authentication (`/api/auth`)
| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Public | Authenticates email + password (BCrypt), returns `accessToken` (JWT) + `user` |
| `POST` | `/api/auth/logout` | Public | Stateless logout acknowledgment |
| `GET` | `/api/auth/me` | Bearer JWT | Returns current authenticated `UserMeResponse` |

---

## 2. Student Endpoints (`/api/student`) — Requires `ROLE_STUDENT`
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/student/dashboard` | Active semester, registration window, assigned advisor, payment clearance, current registration |
| `GET` | `/api/student/profile` | Student profile details |
| `PATCH` | `/api/student/profile/phone` | Update student contact phone (`{ "phone": "..." }`) |
| `GET` | `/api/student/applications` | List all registration applications owned by the authenticated student |
| `GET` | `/api/student/applications/{id}` | Get single application (enforces student ownership) |
| `POST` | `/api/student/applications` | Atomically submit registration application (`PENDING_ADVISOR`) |
| `PATCH` | `/api/student/applications/{id}/withdraw` | Return non-approved application to `DRAFT` |

---

## 3. Advisor Endpoints (`/api/advisor`) — Requires `ROLE_ADVISOR`
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/advisor/dashboard` | Advisor summary counts, profile, and active semester |
| `GET` | `/api/advisor/applications?semesterId=...` | Pending, approved, rejected, and not-applied queues for assigned advisees only |
| `GET` | `/api/advisor/applications/{id}` | Application details (verifies advisor assignment ownership) |
| `PATCH` | `/api/advisor/applications/{id}/approve` | Atomically approve `PENDING_ADVISOR` application (`{ "notes": "..." }`) |
| `PATCH` | `/api/advisor/applications/{id}/reject` | Atomically reject `PENDING_ADVISOR` application (`{ "notes": "..." }`) without deleting |
| `GET` | `/api/advisor/students?semesterId=...` | List assigned advisees |
| `GET` | `/api/advisor/profile` | Advisor profile details |

---

## 4. Courses & Shared Endpoints
| Method | Endpoint | Auth | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/courses` | Bearer JWT | List active courses (`?semesterId=&batch=&query=&category=&eligibleOnly=`) |
| `GET` | `/api/courses/{id}` | Bearer JWT | Course details + active semester sections |
| `GET` | `/api/courses/semesters` | Bearer JWT | List semesters ordered by active/year |
| `GET` | `/api/dashboard` | Bearer JWT | Polymorphic role-based dashboard dispatch (`DashboardProvider`) |
| `GET` | `/api/health` | Public | Service health check |
