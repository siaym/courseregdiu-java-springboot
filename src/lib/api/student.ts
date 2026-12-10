import { apiRequest } from "@/lib/api/client";
import type { BackendUserMe } from "@/lib/api/server-client";

export interface BackendScheduleSlot {
  day: "Saturday" | "Sunday" | "Monday" | "Tuesday" | "Wednesday" | "Thursday" | "Friday";
  start_time: string;
  end_time: string;
  room?: string;
}

export interface BackendRegistrationItem {
  itemId: string;
  courseId: string;
  courseCode: string;
  courseTitle: string;
  credits: number;
  category: string;
  sectionId: string | null;
  sectionName: string;
  room: string | null;
  instructorName: string | null;
  schedule: BackendScheduleSlot[];
  courseType: "general" | "retake";
  itemStatus: string;
}

export interface BackendRegistrationApplication {
  id: string;
  studentId: string;
  studentName: string;
  studentDiuId: string | null;
  studentEmail: string | null;
  studentBatch: string | null;
  studentDepartment: string | null;
  studentCgpa: number | null;
  studentCompletedCredits: number | null;
  semesterId: string;
  semesterLabel: string;
  status: "draft" | "pending_advisor" | "approved" | "rejected" | "dropped";
  previousSection: string | null;
  desiredSection: string | null;
  paymentCleared: boolean;
  paymentReference: string | null;
  advisorId: string | null;
  submittedAt: string | null;
  reviewedAt: string | null;
  advisorNotes: string | null;
  totalCredits: number;
  generalCourseCount: number;
  retakeCourseCount: number;
  items: BackendRegistrationItem[];
}

export interface BackendStudentDashboard {
  profile: BackendUserMe;
  activeSemester: {
    id: string;
    year: number;
    season: string;
    name: string | null;
    label: string;
    isActive: boolean;
    registrationStartsAt: string | null;
    registrationEndsAt: string | null;
  };
  registrationWindowLabel: string;
  registrationStatus: "draft" | "pending_advisor" | "approved" | "rejected" | "dropped" | "not_submitted";
  paymentCleared: boolean;
  paymentReference: string | null;
  assignedAdvisor: {
    fullName: string;
    designation?: string | null;
    email: string;
    phone?: string | null;
    departmentCode: string | null;
    roomNumber: string | null;
    schedule?: string | null;
  } | null;
  currentRegistration: BackendRegistrationApplication | null;
}

export async function submitRegistrationApplication(payload: {
  semesterId?: string;
  previousSection: string;
  desiredSection: string;
  isPaid: boolean;
  courses: Array<{
    courseId: string;
    sectionId: string;
    courseType: "general" | "retake";
  }>;
}): Promise<BackendRegistrationApplication> {
  const res = await apiRequest<BackendRegistrationApplication>("/api/student/applications", {
    method: "POST",
    body: JSON.stringify(payload),
  });
  return res.data;
}

export async function withdrawRegistrationApplication(id: string): Promise<BackendRegistrationApplication> {
  const res = await apiRequest<BackendRegistrationApplication>(`/api/student/applications/${id}/withdraw`, {
    method: "PATCH",
  });
  return res.data;
}

export async function updateStudentPhone(phone: string): Promise<BackendUserMe> {
  const res = await apiRequest<BackendUserMe>("/api/student/profile/phone", {
    method: "PATCH",
    body: JSON.stringify({ phone }),
  });
  return res.data;
}

export async function completeStudentOnboarding(payload: {
  fullName: string;
  diuId: string;
  batch: string;
  departmentCode?: string;
}): Promise<BackendUserMe> {
  const res = await apiRequest<BackendUserMe>("/api/student/onboarding", {
    method: "POST",
    body: JSON.stringify(payload),
  });
  return res.data;
}
