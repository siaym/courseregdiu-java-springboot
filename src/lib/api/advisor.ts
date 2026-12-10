import { apiRequest } from "@/lib/api/client";
import type { BackendUserMe } from "@/lib/api/server-client";
import type { BackendRegistrationApplication } from "@/lib/api/student";

export interface BackendAdviseeStudent {
  assignmentId: string;
  studentId: string;
  fullName: string;
  diuId: string | null;
  email: string;
  batch: string | null;
  departmentCode: string | null;
  cgpa: number | null;
  completedCredits: number | null;
  phone: string | null;
  assignedAt: string;
  currentRegistrationStatus: string;
  currentRegistrationId: string | null;
}

export interface BackendAdvisorQueue {
  advisor: BackendUserMe;
  semesters: Array<{
    id: string;
    year: number;
    season: "spring" | "summer" | "fall";
    name: string | null;
    label: string;
    isActive: boolean;
    registrationStartsAt: string | null;
    registrationEndsAt: string | null;
  }>;
  selectedSemester: {
    id: string;
    year: number;
    season: "spring" | "summer" | "fall";
    name: string | null;
    label: string;
    isActive: boolean;
    registrationStartsAt: string | null;
    registrationEndsAt: string | null;
  };
  pendingCount: number;
  approvedCount: number;
  rejectedCount: number;
  notAppliedCount: number;
  totalAssignedCount: number;
  pending: BackendRegistrationApplication[];
  approved: BackendRegistrationApplication[];
  rejected: BackendRegistrationApplication[];
  notApplied: BackendAdviseeStudent[];
}

export interface BackendAdvisorDashboard {
  profile: BackendUserMe;
  advisorProfile: {
    fullName: string;
    designation?: string | null;
    email: string;
    phone?: string | null;
    departmentCode: string | null;
    roomNumber: string | null;
    schedule?: string | null;
  };
  activeSemester: {
    id: string;
    year: number;
    season: "spring" | "summer" | "fall";
    name: string | null;
    label: string;
    isActive: boolean;
  };
  pendingCount: number;
  approvedCount: number;
  rejectedCount: number;
  notAppliedCount: number;
  totalAssignedCount: number;
}

export async function fetchAdvisorQueue(semesterId?: string): Promise<BackendAdvisorQueue> {
  const qs = semesterId ? `?semesterId=${encodeURIComponent(semesterId)}` : "";
  const res = await apiRequest<BackendAdvisorQueue>(`/api/advisor/applications${qs}`);
  return res.data;
}

export async function approveStudentApplication(
  registrationId: string,
  notes?: string
): Promise<BackendRegistrationApplication> {
  const res = await apiRequest<BackendRegistrationApplication>(
    `/api/advisor/applications/${registrationId}/approve`,
    {
      method: "PATCH",
      body: JSON.stringify({ notes: notes || null }),
    }
  );
  return res.data;
}

export async function rejectStudentApplication(
  registrationId: string,
  notes?: string
): Promise<BackendRegistrationApplication> {
  const res = await apiRequest<BackendRegistrationApplication>(
    `/api/advisor/applications/${registrationId}/reject`,
    {
      method: "PATCH",
      body: JSON.stringify({ notes: notes || null }),
    }
  );
  return res.data;
}

export async function updateAdvisorProfile(payload: {
  phone?: string;
  roomNumber?: string;
  schedule?: string;
}) {
  const res = await apiRequest<{
    fullName: string;
    designation?: string | null;
    email: string;
    phone?: string | null;
    departmentCode: string | null;
    roomNumber: string | null;
    schedule?: string | null;
  }>("/api/advisor/profile", {
    method: "PATCH",
    body: JSON.stringify(payload),
  });
  return res.data;
}

export async function reassignApplicationSection(
  registrationId: string,
  itemId: string,
  newSectionId: string
): Promise<BackendRegistrationApplication> {
  const res = await apiRequest<BackendRegistrationApplication>(
    `/api/advisor/applications/${registrationId}/sections`,
    {
      method: "PATCH",
      body: JSON.stringify({ itemId, newSectionId }),
    }
  );
  return res.data;
}
