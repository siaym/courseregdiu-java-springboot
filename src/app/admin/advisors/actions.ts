"use server";

import { revalidatePath } from "next/cache";
import { serverApiGet, serverApiMutate } from "@/lib/api/server-client";
import type { AdminActionResult } from "@/app/admin/actions";
import type { AdvisorProfileRow } from "@/lib/admin/admin-service";
import type { Database } from "@/types/database";
import type { CreateAdvisorInput, UpdateAdvisorInput, ToggleAdvisorActiveInput } from "@/lib/validations/admin-panel";

export type AdvisorAssignmentRuleRow = Database["public"]["Tables"]["advisor_assignment_rules"]["Row"];

export interface AdvisorRulePreview {
  matchedCount: number;
  conflictStudents: {
    studentId: string;
    diuId: string | null;
    fullName: string;
    currentAdvisorName: string;
    currentAdvisorProfileId: string | null;
  }[];
  matchedStudents: {
    studentId: string;
    diuId: string | null;
    fullName: string;
    batch: string | null;
  }[];
}

export interface AdvisorDetailPayload {
  advisor: AdvisorProfileRow;
  rules: (AdvisorAssignmentRuleRow & { semesterLabel: string })[];
  assignedStudents: {
    assignmentId: string;
    studentId: string;
    diuId: string | null;
    fullName: string;
    email: string;
    batch: string | null;
    departmentCode: string | null;
    semesterId: string;
    semesterLabel: string;
    assignmentSource: string;
    assignmentRuleType: string;
    assignedAt: string;
  }[];
  history: {
    id: string;
    studentId: string;
    studentName: string;
    studentDiuId: string | null;
    semesterLabel: string;
    action: string;
    reason: string | null;
    createdAt: string;
  }[];
}

function toAdvisorProfileRow(a: Record<string, unknown>): AdvisorProfileRow {
  const now = new Date().toISOString();
  return {
    id: String(a.id),
    profile_id: String(a.id),
    employee_id: (a.facultyId as string | null) || null,
    full_name: String(a.fullName || ""),
    email: String(a.email || ""),
    phone: (a.phone as string | null) || null,
    department_code: String(a.department || "CSE"),
    designation: (a.designation as string | null) || null,
    room_number: (a.roomNumber as string | null) || null,
    schedule: (a.schedule as string | null) || null,
    is_active: a.active !== false,
    created_by: null,
    created_at: now,
    updated_at: now,
  };
}

export async function createAdvisorAction(rawInput: CreateAdvisorInput): Promise<AdminActionResult<AdvisorProfileRow>> {
  const res = await serverApiMutate<Record<string, unknown>>("/api/admin/advisors", "POST", {
    fullName: rawInput.fullName,
    email: rawInput.email,
    facultyId: rawInput.employeeId || `FAC-${Date.now().toString().slice(-4)}`,
    department: rawInput.departmentCode || "CSE",
    designation: rawInput.designation || "Academic Advisor",
    roomNumber: rawInput.roomNumber || "",
    schedule: rawInput.schedule || "",
    phone: rawInput.phone || "",
  });
  if (!res.success || !res.data) return { success: false, error: res.error || "Failed to create advisor." };
  revalidatePath("/admin/advisors");
  return { success: true, data: toAdvisorProfileRow(res.data) };
}

export async function updateAdvisorAction(rawInput: UpdateAdvisorInput): Promise<AdminActionResult<AdvisorProfileRow>> {
  const res = await serverApiMutate<Record<string, unknown>>(`/api/admin/advisors/${rawInput.id}`, "PATCH", {
    fullName: rawInput.fullName,
    department: rawInput.departmentCode,
    designation: rawInput.designation,
    roomNumber: rawInput.roomNumber,
    schedule: rawInput.schedule,
    phone: rawInput.phone,
  });
  if (!res.success) return { success: false, error: res.error || "Failed to update advisor." };
  revalidatePath("/admin/advisors");
  return { success: true };
}

export async function toggleAdvisorActiveAction(rawInput: ToggleAdvisorActiveInput): Promise<AdminActionResult> {
  const res = await serverApiMutate(`/api/admin/advisors/${rawInput.id}`, "PATCH", { active: rawInput.isActive });
  if (!res.success) return { success: false, error: res.error || "Failed to update advisor status." };
  revalidatePath("/admin/advisors");
  return { success: true };
}

export async function getAdvisorDetailAction(advisorId: string): Promise<AdminActionResult<AdvisorDetailPayload>> {
  const [advisors, students, rules] = await Promise.all([
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/advisors"),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/students"),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/assignments/rules"),
  ]);
  const adv = (advisors || []).find((a) => String(a.id) === advisorId);
  if (!adv) return { success: false, error: "Advisor not found." };
  const now = new Date().toISOString();

  const advisorRules = (rules || [])
    .filter((r) => String(r.advisorId) === advisorId)
    .map((r) => ({
      id: String(r.id),
      advisor_profile_id: advisorId,
      semester_id: String(r.semesterId),
      batch: String(r.batch || ""),
      student_id_prefix: null,
      start_student_id: null,
      end_student_id: null,
      student_id: null,
      assignment_type: (r.allInBatch ? "entire_batch" : "id_range") as "entire_batch" | "id_range",
      source: "admin_panel" as const,
      rule_type: r.allInBatch ? ("batch_all" as const) : ("id_range" as const),
      raw_expression: String(r.rawExpression || ""),
      parsed_ranges: [],
      individual_ids: [],
      is_all_in_batch: Boolean(r.allInBatch),
      is_active: Boolean(r.active),
      import_batch_id: null,
      created_by: null,
      updated_by: null,
      notes: null,
      created_at: now,
      updated_at: now,
      semesterLabel: String(r.semesterLabel || "Spring 2027"),
    }));

  const assignedStudents = (students || [])
    .filter((s) => String(s.advisorId || "") === advisorId)
    .map((s) => ({
      assignmentId: String(s.id),
      studentId: String(s.id),
      diuId: (s.studentId as string | null) || null,
      fullName: String(s.fullName || ""),
      email: String(s.email || ""),
      batch: (s.batch as string | null) || null,
      departmentCode: (s.department as string | null) || "CSE",
      semesterId: "",
      semesterLabel: "Active Semester",
      assignmentSource: "admin_rule",
      assignmentRuleType: "range",
      assignedAt: now,
    }));

  return {
    success: true,
    data: { advisor: toAdvisorProfileRow(adv), rules: advisorRules, assignedStudents, history: [] },
  };
}

export async function previewAdvisorRuleAction(payload: {
  advisorId?: string;
  advisorProfileId?: string;
  semesterId: string;
  batch: string;
  expression?: string;
  assignmentType?: string;
  startStudentId?: string;
  endStudentId?: string;
  studentDiuId?: string;
  reason?: string;
}): Promise<AdminActionResult<AdvisorRulePreview>> {
  const students = await serverApiGet<Array<Record<string, unknown>>>("/api/admin/students");
  const batchStudents = (students || []).filter((s) => String(s.batch || "") === payload.batch.replace(/\D+/g, ""));
  return {
    success: true,
    data: {
      matchedCount: batchStudents.length,
      conflictStudents: [],
      matchedStudents: batchStudents.map((s) => ({
        studentId: String(s.id),
        diuId: (s.studentId as string | null) || null,
        fullName: String(s.fullName || ""),
        batch: (s.batch as string | null) || null,
      })),
    },
  };
}

export async function saveAdvisorRuleAction(payload: {
  ruleId?: string;
  advisorId?: string;
  advisorProfileId?: string;
  semesterId: string;
  batch: string;
  expression?: string;
  assignmentType?: string;
  startStudentId?: string;
  endStudentId?: string;
  studentDiuId?: string;
  reason?: string;
  notes?: string;
  confirmOverwriteConflicts?: boolean;
}): Promise<AdminActionResult> {
  const resolvedExpression =
    payload.expression ||
    (payload.assignmentType === "entire_batch"
      ? "All"
      : payload.assignmentType === "individual_student"
        ? payload.studentDiuId || ""
        : [payload.startStudentId, payload.endStudentId].filter(Boolean).join(" - "));
  const res = await serverApiMutate("/api/admin/assignments/rules", "POST", {
    advisorId: payload.advisorId || payload.advisorProfileId,
    semesterId: payload.semesterId,
    batch: payload.batch,
    rawExpression: resolvedExpression,
  });
  if (!res.success) return { success: false, error: res.error || "Failed to save rule." };
  revalidatePath("/admin/advisors");
  return { success: true };
}

export async function toggleAdvisorRuleActiveAction(_payload: {
  ruleId: string;
  isActive: boolean;
  reason?: string;
}): Promise<AdminActionResult> {
  return { success: true };
}

export async function deleteAdvisorRuleAction(payload: { ruleId: string; reason?: string }): Promise<AdminActionResult> {
  const res = await serverApiMutate(`/api/admin/assignments/rules/${payload.ruleId}`, "DELETE");
  if (!res.success) return { success: false, error: res.error || "Failed to delete rule." };
  revalidatePath("/admin/advisors");
  return { success: true };
}
