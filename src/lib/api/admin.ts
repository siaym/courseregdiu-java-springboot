import { apiRequest } from "@/lib/api/client";
import type { BackendCourseDto, BackendSectionDto } from "@/lib/api/courses";
import type { BackendRegistrationApplication } from "@/lib/api/student";

export interface AdminDashboardStats {
  totalStudents: number;
  totalAdvisors: number;
  totalCourses: number;
  totalRegistrations: number;
  pendingRegistrations: number;
  approvedRegistrations: number;
  rejectedRegistrations: number;
  activeSemester: {
    id: string;
    label: string;
    year: number;
    season: string;
    isActive: boolean;
  } | null;
  recentAuditLogs: Array<{
    id: string;
    actorEmail: string | null;
    action: string;
    entityType: string;
    entityId: string | null;
    reason: string | null;
    details: string | null;
    createdAt: string;
  }>;
}

export const adminApi = {
  getDashboard: () => apiRequest<AdminDashboardStats>("/api/admin/dashboard").then((r) => r.data),
  getAuditLogs: () => apiRequest<AdminDashboardStats["recentAuditLogs"]>("/api/admin/audit").then((r) => r.data),

  getAdvisors: () => apiRequest<Array<Record<string, unknown>>>("/api/admin/advisors").then((r) => r.data),
  createAdvisor: (body: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>("/api/admin/advisors", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),
  updateAdvisor: (id: string, body: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>(`/api/admin/advisors/${id}`, { method: "PATCH", body: JSON.stringify(body) }).then((r) => r.data),

  getStudents: () => apiRequest<Array<Record<string, unknown>>>("/api/admin/students").then((r) => r.data),
  reassignAdvisor: (studentId: string, advisorId: string) =>
    apiRequest("/api/admin/assignments/reassign", { method: "POST", body: JSON.stringify({ studentId, advisorId }) }).then((r) => r.data),
  getRules: (semesterId?: string) =>
    apiRequest<Array<Record<string, unknown>>>(`/api/admin/assignments/rules${semesterId ? `?semesterId=${semesterId}` : ""}`).then((r) => r.data),
  createRule: (body: Record<string, unknown>) =>
    apiRequest<Record<string, unknown>>("/api/admin/assignments/rules", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),
  deleteRule: (id: string) => apiRequest(`/api/admin/assignments/rules/${id}`, { method: "DELETE" }),
  importRoster: (body: Record<string, unknown>) =>
    apiRequest<{ rulesCreated: number; studentsMatched: number }>("/api/admin/import/roster", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),

  getSemesters: () => apiRequest<Array<Record<string, unknown>>>("/api/admin/semesters").then((r) => r.data),
  createSemester: (body: Record<string, unknown>) =>
    apiRequest("/api/admin/semesters", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),
  activateSemester: (id: string) => apiRequest(`/api/admin/semesters/${id}/activate`, { method: "PATCH" }).then((r) => r.data),
  archiveSemester: (id: string) => apiRequest(`/api/admin/semesters/${id}/archive`, { method: "PATCH" }).then((r) => r.data),
  advanceSemester: (body: Record<string, unknown> = {}) =>
    apiRequest("/api/admin/semesters/advance", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),

  getBatches: () => apiRequest<Array<Record<string, unknown>>>("/api/admin/batches").then((r) => r.data),
  createBatch: (body: Record<string, unknown>) =>
    apiRequest("/api/admin/batches", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),
  updateBatch: (id: string, body: Record<string, unknown>) =>
    apiRequest(`/api/admin/batches/${id}`, { method: "PATCH", body: JSON.stringify(body) }).then((r) => r.data),
  deleteBatch: (id: string) => apiRequest(`/api/admin/batches/${id}`, { method: "DELETE" }),
  getBatchCourses: (semesterId?: string, batch?: string) => {
    const p = new URLSearchParams();
    if (semesterId) p.set("semesterId", semesterId);
    if (batch) p.set("batch", batch);
    const qs = p.toString() ? `?${p.toString()}` : "";
    return apiRequest<Array<Record<string, unknown>>>(`/api/admin/batch-courses${qs}`).then((r) => r.data);
  },
  addBatchCourse: (body: Record<string, unknown>) =>
    apiRequest("/api/admin/batch-courses", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),
  removeBatchCourse: (id: string) => apiRequest(`/api/admin/batch-courses/${id}`, { method: "DELETE" }),

  getCourses: () => apiRequest<BackendCourseDto[]>("/api/admin/courses").then((r) => r.data),
  createCourse: (body: Record<string, unknown>) =>
    apiRequest<BackendCourseDto>("/api/admin/courses", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),
  updateCourse: (id: string, body: Record<string, unknown>) =>
    apiRequest<BackendCourseDto>(`/api/admin/courses/${id}`, { method: "PATCH", body: JSON.stringify(body) }).then((r) => r.data),
  importCourses: (rows: Array<Record<string, unknown>>) =>
    apiRequest<{ created: number; skipped: number }>("/api/admin/courses/import", { method: "POST", body: JSON.stringify(rows) }).then((r) => r.data),
  createSection: (body: Record<string, unknown>) =>
    apiRequest<BackendSectionDto>("/api/admin/sections", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),

  getPayments: (semesterId?: string) =>
    apiRequest<Array<Record<string, unknown>>>(`/api/admin/payments${semesterId ? `?semesterId=${semesterId}` : ""}`).then((r) => r.data),
  updatePayment: (body: Record<string, unknown>) =>
    apiRequest("/api/admin/payments", { method: "PATCH", body: JSON.stringify(body) }).then((r) => r.data),

  getRegistrations: () => apiRequest<BackendRegistrationApplication[]>("/api/admin/registrations").then((r) => r.data),
  deleteRegistration: (id: string) => apiRequest(`/api/admin/registrations/${id}`, { method: "DELETE" }),

  getAuthorizedEmails: () => apiRequest<Array<Record<string, unknown>>>("/api/admin/emails").then((r) => r.data),
  authorizeEmail: (body: Record<string, unknown>) =>
    apiRequest("/api/admin/emails", { method: "POST", body: JSON.stringify(body) }).then((r) => r.data),
  toggleEmail: (id: string) => apiRequest(`/api/admin/emails/${id}/toggle`, { method: "PATCH" }).then((r) => r.data),
  revokeEmail: (id: string) => apiRequest(`/api/admin/emails/${id}`, { method: "DELETE" }),

  getSettings: () => apiRequest<{ emailAuthEnabled: boolean; demoBypassEnabled: boolean }>("/api/admin/settings").then((r) => r.data),
  updateSetting: (key: string, enabled: boolean) =>
    apiRequest<{ emailAuthEnabled: boolean; demoBypassEnabled: boolean }>("/api/admin/settings", {
      method: "PATCH",
      body: JSON.stringify({ key, enabled }),
    }).then((r) => r.data),
};
