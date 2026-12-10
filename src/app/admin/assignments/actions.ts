"use server";

import { revalidatePath } from "next/cache";
import { serverApiGet, serverApiMutate } from "@/lib/api/server-client";
import type { AdminActionResult } from "@/app/admin/actions";

export interface StudentAssignmentOverviewRow {
  studentId: string;
  diuId: string | null;
  studentName: string;
  studentEmail: string;
  batch: string | null;
  departmentCode: string | null;
  assignmentId: string | null;
  advisorProfileId: string | null;
  advisorName: string | null;
  advisorEmail: string | null;
  semesterId: string;
  assignmentSource: string | null;
  assignmentRuleType: string | null;
  sourceRangeRaw: string | null;
  assignmentStatus: "assigned" | "unassigned" | "conflict";
  lastUpdated: string | null;
  updatedByName: string | null;
}

export interface StudentAssignmentHistoryItem {
  id: string;
  action: string;
  previousAdvisorName: string | null;
  newAdvisorName: string | null;
  assignmentSource: string;
  assignmentRuleType: string;
  reason: string | null;
  createdAt: string;
}

export async function getStudentAssignmentHistoryAction(
  _studentId: string,
  _semesterId?: string
): Promise<AdminActionResult<StudentAssignmentHistoryItem[]>> {
  return { success: true, data: [] };
}

export async function assignIndividualStudentAction(payload: {
  studentId: string;
  advisorProfileId: string;
  semesterId: string;
  reason?: string;
}): Promise<AdminActionResult> {
  const res = await serverApiMutate("/api/admin/assignments/reassign", "POST", {
    studentId: payload.studentId,
    advisorId: payload.advisorProfileId,
  });
  if (!res.success) return { success: false, error: res.error || "Failed to assign student." };
  revalidatePath("/admin/assignments");
  return { success: true };
}

export async function bulkAssignStudentsAction(payload: {
  studentIds?: string[];
  advisorProfileId: string;
  semesterId: string;
  batch?: string;
  ruleType?: string;
  source?: string;
  sourceRangeRaw?: string;
  overrideExistingIndividual?: boolean;
  rangeExpression?: string;
  expression?: string;
  reason?: string;
}): Promise<AdminActionResult<{ assignedCount: number; skippedIndividualCount: number }>> {
  const expr = payload.rangeExpression || payload.sourceRangeRaw || payload.expression;
  if (expr && payload.batch) {
    const res = await serverApiMutate<{ matchedStudentsCount?: number }>("/api/admin/assignments/rules", "POST", {
      advisorId: payload.advisorProfileId,
      semesterId: payload.semesterId,
      batch: payload.batch,
      rawExpression: expr,
    });
    if (!res.success) return { success: false, error: res.error || "Bulk assignment failed." };
    revalidatePath("/admin/assignments");
    return {
      success: true,
      data: { assignedCount: res.data?.matchedStudentsCount ?? 0, skippedIndividualCount: 0 },
    };
  }

  let count = 0;
  for (const sid of payload.studentIds || []) {
    const r = await serverApiMutate("/api/admin/assignments/reassign", "POST", {
      studentId: sid,
      advisorId: payload.advisorProfileId,
    });
    if (r.success) count++;
  }
  revalidatePath("/admin/assignments");
  return { success: true, data: { assignedCount: count, skippedIndividualCount: 0 } };
}

export async function previewRangeMatchAction(payload: {
  semesterId: string;
  batch?: string;
  rangeExpression?: string;
  expression?: string;
}): Promise<AdminActionResult<{
  matchedStudents: Array<{
    id: string;
    diuId: string | null;
    fullName: string;
    batch: string | null;
    hasIndividualAssignment: boolean;
  }>;
  count: number;
}>> {
  const students = await serverApiGet<Array<Record<string, unknown>>>("/api/admin/students");
  const normBatch = (payload.batch || "").replace(/\D+/g, "");
  const matched = (students || []).filter((s) => !normBatch || String(s.batch || "") === normBatch);
  return {
    success: true,
    data: {
      matchedStudents: matched.map((s) => ({
        id: String(s.id),
        diuId: (s.studentId as string | null) || null,
        fullName: String(s.fullName || ""),
        batch: (s.batch as string | null) || null,
        hasIndividualAssignment: Boolean(s.advisorId),
      })),
      count: matched.length,
    },
  };
}
