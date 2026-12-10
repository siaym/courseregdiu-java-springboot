# SETUP GUIDE — CourseRegDIU (Independent Java 21 + Spring Boot + PostgreSQL + Next.js)

## Prerequisites
- **Java 21 (JDK 21)**
- **Node.js 20+ & npm**
- **Docker** (for local PostgreSQL 16 + pgAdmin) or any PostgreSQL 15+ instance (e.g. Railway)

---

## 1. Start the Independent PostgreSQL Database
Using Docker Compose in `backend/`:
```bash
cd backend
docker compose up -d
```
This starts:
- **PostgreSQL 16** on `localhost:5432` (`courseregdiu` / `coursereg_user` / `coursereg_password`)
- **pgAdmin 4** on `http://localhost:5050` (`admin@diu.edu.bd` / `admin`)

---

## 2. Run the Spring Boot Backend
### Option A: Against PostgreSQL (`prod` profile — default)
```bash
cd backend
.\mvnw.cmd spring-boot:run
```
On first boot, Hibernate creates the new schema (`ddl-auto: update`) and `DemoPasswordInitializer` seeds demo advisors, students, semesters, courses, sections, and sample registration data.

### Option B: Zero-Dependency Local Demo (`local` profile — H2 PostgreSQL-compatibility mode)
```bash
cd backend
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=local
```
Backend runs at `http://localhost:8080`. Health check: `GET http://localhost:8080/api/health`.

---

## 3. Run the Next.js Frontend
```bash
npm install
npm run dev
```
Frontend runs at `http://localhost:3000/login` and connects exclusively to `http://localhost:8080` (`NEXT_PUBLIC_API_BASE_URL`).

---

## 4. Run Automated Backend Tests
```bash
cd backend
.\mvnw.cmd test
```
