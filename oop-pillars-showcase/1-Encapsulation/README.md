# 1. Encapsulation

## Concept
Bundling data (fields) and the domain methods that validate/mutate that data inside a single class while hiding internal state (`private` fields) from direct external modification.

## What Functionality It Performs in CourseRegDIU

### 1. User Identity & Profile Safety (`BaseUser.java`)
- **Live path:** `backend/src/main/java/com/courseregdiu/user/entity/BaseUser.java`
- **Site feature:** Login, Onboarding, and Profile Phone Update (`/login`, `/onboarding`, `/student/profile`).
- **How it works:**
  - `email`, `passwordHash`, `phone`, `fullName`, and `role` are `private`.
  - `setEmail(String email)` automatically trims and lowercases emails so `@diu.edu.bd` and authorized personal email checks never fail due to casing.
  - `updatePhone(String phone)` validates length (7–20 characters) and updates `updatedAt`.

### 2. Registration Aggregate & State Protection (`Registration.java`)
- **Live path:** `backend/src/main/java/com/courseregdiu/registration/entity/Registration.java`
- **Site feature:** Student Course Registration Submission, Withdrawal, and Advisor Approval/Rejection (`/courses`, `/advisor/review/[id]`).
- **How it works:**
  - `status`, `items`, `submittedAt`, `reviewedAt`, and `advisorNotes` are `private`.
  - `getItems()` returns `Collections.unmodifiableList(items)` so callers cannot bypass the aggregate root to add/remove courses.
  - All mutations go through guarded domain methods: `submitForReview(...)`, `approve(...)`, `reject(...)`, and `withdrawToDraft()`.

### 3. Section Seat Capacity Enforcement (`Section.java`)
- **Live path:** `backend/src/main/java/com/courseregdiu/course/entity/Section.java`
- **Site feature:** Preventing section over-enrollment (50 theory / 25 lab seats) during Advisor Approval.
- **How it works:**
  - `capacity` and `enrolledCount` are `private`.
  - `hasCapacityForApproval()` checks `enrolledCount < capacity`.
  - `incrementEnrolledCount()` throws `InvalidApplicationStateException` if `enrolledCount >= capacity`, and `decrementEnrolledCount()` safely decrements without going below `0`.
