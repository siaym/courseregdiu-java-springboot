import type { BackendUserMe } from "@/lib/api/server-client";
import type { BackendRegistrationApplication, BackendStudentDashboard } from "@/lib/api/student";
import type { BackendAdvisorQueue } from "@/lib/api/advisor";
import type { AdvisorQueueData } from "@/lib/advisor/queue-service";
import type { AdvisorHistoryRecord, AdvisorReviewDetail } from "@/lib/advisor/review-service";
import type { PaymentClearanceRecord } from "@/lib/payment/payment-service";
import type { Database, UserRole } from "@/types/database";
import type { StudentRegistrationApplication } from "@/lib/mock/data";

type Profile = Database["public"]["Tables"]["profiles"]["Row"];

export function toAppShellUser(profile: Profile) {
  return {
    email: profile.email,
    user_metadata: {
      full_name: profile.full_name,
      avatar_url: profile.avatar_url || undefined,
    },
  };
}

export function toPaymentClearanceRecord(
  dashboard: BackendStudentDashboard | null | undefined,
  profile: Profile
): PaymentClearanceRecord | null {
  if (!dashboard) return null;
  const now = new Date().toISOString();
  return {
    id: "clearance",
    studentId: profile.id,
    studentName: profile.full_name,
    studentDiuId: profile.diu_id || "",
    studentBatch: profile.batch || "",
    semesterId: dashboard.activeSemester.id,
    status: dashboard.paymentCleared ? "cleared" : "awaiting_verification",
    referenceCode: dashboard.paymentReference,
    notes: null,
    verifiedBy: null,
    verifiedAt: null,
    createdAt: now,
    updatedAt: now,
  };
}

export function toProfileRow(user: BackendUserMe): Profile {
  const now = new Date().toISOString();
  return {
    id: user.id,
    diu_id: user.diuId,
    full_name: user.fullName,
    email: user.email,
    role: user.role as UserRole,
    department_code: user.departmentCode,
    cgpa: user.cgpa,
    completed_credits: user.completedCredits,
    phone: user.phone,
    avatar_url: user.avatarUrl,
    onboarding_completed: user.onboardingCompleted,
    batch: user.batch,
    created_at: now,
    updated_at: now,
  };
}

export function toStudentRegistrationApplication(
  app: BackendRegistrationApplication
): StudentRegistrationApplication {
  const submittedDate = app.submittedAt ? new Date(app.submittedAt) : new Date();
  return {
    registration: {
      id: app.id,
      student_id: app.studentId,
      semester_id: app.semesterId,
      status: app.status,
      submitted_at: app.submittedAt,
      advisor_id: app.advisorId,
      reviewed_at: app.reviewedAt,
      advisor_notes: app.advisorNotes,
      payment_cleared: app.paymentCleared,
      payment_reference: app.paymentReference,
      previous_section: app.previousSection,
      desired_section: app.desiredSection,
      created_at: app.submittedAt || submittedDate.toISOString(),
      updated_at: app.reviewedAt || app.submittedAt || submittedDate.toISOString(),
    },
    student: {
      id: app.studentId,
      diu_id: app.studentDiuId,
      full_name: app.studentName,
      email: app.studentEmail || "",
      role: "student",
      department_code: app.studentDepartment,
      cgpa: app.studentCgpa,
      completed_credits: app.studentCompletedCredits,
      phone: null,
      avatar_url: null,
      onboarding_completed: true,
      batch: app.studentBatch,
      created_at: submittedDate.toISOString(),
      updated_at: submittedDate.toISOString(),
      authorized_alternative_email: null,
    },
    semester: {
      id: app.semesterId,
      year: new Date().getFullYear(),
      season: "spring",
      name: app.semesterLabel,
      is_active: true,
      registration_starts_at: null,
      registration_ends_at: null,
      created_at: submittedDate.toISOString(),
    },
    formattedApplicationDate:
      submittedDate.toLocaleDateString("en-US", { month: "short", day: "numeric", year: "numeric" }) +
      " • " +
      submittedDate.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" }),
    isUnderReview: false,
    totalCredits: Number(app.totalCredits) || 0,
    totalCourses: app.items.length,
    items: app.items.map((item) => ({
      item: {
        id: item.itemId,
        registration_id: app.id,
        section_id: item.sectionId,
        course_id: item.courseId,
        course_code_snapshot: item.courseCode,
        course_title_snapshot: item.courseTitle,
        credits_snapshot: item.credits,
        category_snapshot: item.category,
        classification: item.courseType,
        course_type: item.courseType,
        status: item.itemStatus as "enrolled" | "waitlisted" | "dropped",
        created_at: app.submittedAt || submittedDate.toISOString(),
      },
      course_type: item.courseType,
      course: {
        id: item.courseId,
        code: item.courseCode,
        title: item.courseTitle,
        credits: item.credits,
        department_code: app.studentDepartment || "CSE",
        prerequisite_codes: [],
        syllabus_url: null,
        category: item.category,
        created_at: submittedDate.toISOString(),
      },
      section: {
        id: item.sectionId || item.itemId,
        course_id: item.courseId,
        semester_id: app.semesterId,
        section_name: item.sectionName || app.desiredSection || "TBD",
        capacity: 40,
        enrolled_count: 20,
        room: item.room,
        schedule: item.schedule || [],
        instructor_name: item.instructorName,
        course_code: item.courseCode,
        course_title: item.courseTitle,
        credits: item.credits,
        created_at: submittedDate.toISOString(),
      },
    })),
  };
}

function formatShortDateTime(iso: string | null): string {
  if (!iso) return "N/A";
  const d = new Date(iso);
  return (
    d.toLocaleDateString("en-US", { month: "short", day: "numeric", year: "numeric" }) +
    " • " +
    d.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })
  );
}

function toStudentProfileFromApp(app: BackendRegistrationApplication) {
  const now = new Date().toISOString();
  return {
    id: app.studentId,
    diu_id: app.studentDiuId,
    full_name: app.studentName,
    email: app.studentEmail || "",
    role: "student" as const,
    department_code: app.studentDepartment,
    cgpa: app.studentCgpa,
    completed_credits: app.studentCompletedCredits,
    phone: null,
    avatar_url: null,
    onboarding_completed: true,
    batch: app.studentBatch,
    created_at: now,
    updated_at: now,
  };
}

export function toAdvisorQueueData(queue: BackendAdvisorQueue): AdvisorQueueData {
  const now = new Date().toISOString();
  const mapSem = (s: BackendAdvisorQueue["selectedSemester"]) => ({
    id: s.id,
    year: s.year,
    season: s.season,
    name: s.name || s.label,
    is_active: s.isActive,
    registration_starts_at: s.registrationStartsAt,
    registration_ends_at: s.registrationEndsAt,
    created_at: now,
  });

  const selectedSemester = mapSem(queue.selectedSemester);
  const combinedPending = [...queue.pending, ...queue.rejected];

  return {
    advisor: toProfileRow(queue.advisor),
    semesters: queue.semesters.map(mapSem),
    selectedSemester,
    counts: {
      pending: queue.pendingCount + queue.rejectedCount,
      approved: queue.approvedCount,
      notApplied: queue.notAppliedCount,
      totalAssigned: queue.totalAssignedCount,
    },
    pending: combinedPending.map((app) => ({
      registrationId: app.id,
      student: toStudentProfileFromApp(app),
      semester: selectedSemester,
      status: app.status === "rejected" ? "rejected" : "pending_advisor",
      statusLabel: app.status === "rejected" ? "Revisions Requested" : "Pending Review",
      isUnderReview: false,
      submittedAt: app.submittedAt,
      formattedDate: formatShortDateTime(app.submittedAt),
      previousSection: app.previousSection || "N/A",
      desiredSection: app.desiredSection || "N/A",
      totalCourses: app.items.length,
      totalCredits: Number(app.totalCredits) || 0,
      generalCourseCount: app.generalCourseCount,
      retakeCourseCount: app.retakeCourseCount,
      paymentCleared: app.paymentCleared,
      paymentReference: app.paymentReference,
    })),
    approved: queue.approved.map((app) => ({
      registrationId: app.id,
      student: toStudentProfileFromApp(app),
      semester: selectedSemester,
      status: "approved" as const,
      statusLabel: "Approved" as const,
      approvedAt: app.reviewedAt,
      formattedDate: formatShortDateTime(app.reviewedAt || app.submittedAt),
      previousSection: app.previousSection || "N/A",
      desiredSection: app.desiredSection || "N/A",
      totalCourses: app.items.length,
      totalCredits: Number(app.totalCredits) || 0,
      generalCourseCount: app.generalCourseCount,
      retakeCourseCount: app.retakeCourseCount,
      paymentCleared: app.paymentCleared,
      paymentReference: app.paymentReference,
      advisorNotes: app.advisorNotes,
    })),
    notApplied: queue.notApplied.map((s) => ({
      assignmentId: s.assignmentId,
      student: {
        id: s.studentId,
        diu_id: s.diuId,
        full_name: s.fullName,
        email: s.email,
        role: "student" as const,
        department_code: s.departmentCode,
        cgpa: s.cgpa,
        completed_credits: s.completedCredits,
        phone: s.phone,
        avatar_url: null,
        onboarding_completed: true,
        batch: s.batch,
        created_at: now,
        updated_at: now,
      },
      assignedAt: s.assignedAt,
      formattedAssignedDate: formatShortDateTime(s.assignedAt),
    })),
  };
}

export function toAdvisorReviewDetail(app: BackendRegistrationApplication): AdvisorReviewDetail {
  return {
    registration: {
      id: app.id,
      status: app.status,
      previous_section: app.previousSection,
      desired_section: app.desiredSection,
      submitted_at: app.submittedAt,
      reviewed_at: app.reviewedAt,
      advisor_notes: app.advisorNotes,
      payment_reference: app.paymentReference,
    },
    semester: {
      id: app.semesterId,
      label: app.semesterLabel,
    },
    student: {
      id: app.studentId,
      full_name: app.studentName,
      diu_id: app.studentDiuId,
      email: app.studentEmail || "",
      phone: null,
      department_code: app.studentDepartment,
      batch: app.studentBatch,
      cgpa: Number(app.studentCgpa) || 0,
      completed_credits: app.studentCompletedCredits || 0,
      alternativeEmails: [],
    },
    paymentClearance: {
      status: app.paymentCleared ? "cleared" : "awaiting_verification",
      reference: app.paymentReference,
      notes: null,
    },
    items: app.items.map((item) => ({
      itemId: item.itemId,
      status: item.itemStatus,
      courseType: item.courseType,
      course: {
        id: item.courseId,
        code: item.courseCode,
        title: item.courseTitle,
        credits: Number(item.credits) || 0,
        prerequisite_codes: [],
      },
      section: {
        id: item.sectionId || item.itemId,
        section_name: item.sectionName || app.desiredSection || "TBD",
        capacity: 40,
        enrolled_count: 20,
        room: item.room,
        instructor_name: item.instructorName,
        schedule: item.schedule || [],
      },
      availableSections: [],
    })),
    totalCredits: Number(app.totalCredits) || 0,
    prevRegistrationId: null,
    nextRegistrationId: null,
  };
}

export function toAdvisorHistoryRecords(queue: BackendAdvisorQueue): AdvisorHistoryRecord[] {
  return [...queue.approved, ...queue.rejected].map((app) => ({
    registrationId: app.id,
    studentId: app.studentId,
    studentName: app.studentName,
    studentDiuId: app.studentDiuId,
    studentBatch: app.studentBatch,
    semesterLabel: app.semesterLabel,
    status: app.status,
    reviewedAt: app.reviewedAt,
    advisorNotes: app.advisorNotes,
    totalCourses: app.items.length,
    totalCredits: Number(app.totalCredits) || 0,
  }));
}
