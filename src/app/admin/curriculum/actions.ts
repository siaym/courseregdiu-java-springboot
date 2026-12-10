"use server";

import { revalidatePath } from "next/cache";
import { serverApiMutate } from "@/lib/api/server-client";
import { CSE_CURRICULUM_DATASET } from "@/lib/curriculum/cse-curriculum-dataset";
import { inspectCourseWorkbook, parseCourseWorksheet, type CourseColumnKey, type ParsedCourseImportRow } from "@/lib/curriculum/course-import-parser";
import type { MasterCourseInput, UpdateMasterCourseInput } from "@/lib/validations/curriculum";
import type { AdminActionResult } from "@/app/admin/actions";
import type { Database } from "@/types/database";

export type MasterCourseRow = Database["public"]["Tables"]["courses"]["Row"];

export async function createMasterCourseAction(rawInput: MasterCourseInput): Promise<AdminActionResult<MasterCourseRow>> {
  const totalCredits = (Number(rawInput.theoryCredits) || 0) + (Number(rawInput.labCredits) || 0) || 3;
  const res = await serverApiMutate<Record<string, unknown>>("/api/admin/courses", "POST", {
    code: rawInput.code,
    title: rawInput.title,
    credits: totalCredits,
    department: rawInput.departmentCode || "CSE",
    category: rawInput.category || "Core",
    description: rawInput.description || "",
  });
  if (!res.success || !res.data) return { success: false, error: res.error || "Failed to create course." };
  revalidatePath("/admin/curriculum");
  return {
    success: true,
    data: {
      id: String(res.data.id),
      code: String(res.data.code),
      title: String(res.data.title),
      credits: Number(res.data.credits),
      department_code: String(res.data.departmentCode || "CSE"),
      prerequisite_codes: [],
      syllabus_url: null,
      category: String(res.data.category || "Core"),
      description: (res.data.description as string | null) || null,
      is_active: true,
      created_at: new Date().toISOString(),
    },
  };
}

export async function updateMasterCourseAction(rawInput: UpdateMasterCourseInput): Promise<AdminActionResult<MasterCourseRow>> {
  const totalCredits = (Number(rawInput.theoryCredits) || 0) + (Number(rawInput.labCredits) || 0) || 3;
  const res = await serverApiMutate<Record<string, unknown>>(`/api/admin/courses/${rawInput.id}`, "PATCH", {
    title: rawInput.title,
    credits: totalCredits,
    department: rawInput.departmentCode,
    category: rawInput.category,
    description: rawInput.description,
  });
  if (!res.success) return { success: false, error: res.error || "Failed to update course." };
  revalidatePath("/admin/curriculum");
  return { success: true };
}

export async function toggleMasterCourseActiveAction(payload: {
  id: string;
  isActive: boolean;
  reason?: string;
}): Promise<AdminActionResult> {
  const res = await serverApiMutate(`/api/admin/courses/${payload.id}`, "PATCH", { active: payload.isActive });
  if (!res.success) return { success: false, error: res.error || "Failed to toggle course." };
  revalidatePath("/admin/curriculum");
  return { success: true };
}

export async function importOfficialCseDatasetAction(): Promise<
  AdminActionResult<{ inserted: number; updated: number; skippedDuplicates: number }>
> {
  const rows = CSE_CURRICULUM_DATASET.map((c) => ({
    code: c.code,
    title: c.title,
    credits: (Number(c.theoryCredits) || 0) + (Number(c.labCredits) || 0) || 3,
    department: c.departmentCode || "CSE",
    category: c.category || "Core",
    description: "",
  }));
  const res = await serverApiMutate<{ created: number; skipped: number }>("/api/admin/courses/import", "POST", rows);
  if (!res.success || !res.data) return { success: false, error: res.error || "Import failed." };
  revalidatePath("/admin/curriculum");
  return { success: true, data: { inserted: res.data.created, updated: 0, skippedDuplicates: res.data.skipped } };
}

export async function inspectCourseImportAction(formData: FormData) {
  const file = formData.get("file") as File | null;
  if (!file) return { success: false, error: "File is required." };
  const buffer = Buffer.from(await file.arrayBuffer());
  const result = await inspectCourseWorkbook(buffer, file.name);
  return { success: true, data: result };
}

export async function parseCourseImportAction(formData: FormData) {
  const file = formData.get("file") as File | null;
  const sheetName = String(formData.get("sheetName") || "");
  const rawMapping = JSON.parse(String(formData.get("columnMapping") || "{}")) as Record<CourseColumnKey, number | null>;
  const mapping: Partial<Record<CourseColumnKey, number>> = {};
  for (const [k, v] of Object.entries(rawMapping)) {
    if (typeof v === "number") mapping[k as CourseColumnKey] = v;
  }
  if (!file) return { success: false, error: "File is required." };
  const buffer = Buffer.from(await file.arrayBuffer());
  const result = await parseCourseWorksheet(buffer, file.name, sheetName, mapping);
  return { success: true, data: result };
}

export async function commitCourseImportAction(payload: {
  rows: ParsedCourseImportRow[];
  fileName?: string;
  worksheetName?: string;
  sourceWorksheet?: string;
  updateExisting?: boolean;
}): Promise<AdminActionResult<{ importedCount: number; skippedCount: number; failedCount: number }>> {
  const validRows = payload.rows.filter((r) => r.errors.length === 0);
  const rows = validRows.map((r) => ({
    code: r.code,
    title: r.title,
    credits: r.totalCredits || 3,
    department: "CSE",
    category: r.category || "Core",
    description: "",
  }));
  const res = await serverApiMutate<{ created: number; skipped: number }>("/api/admin/courses/import", "POST", rows);
  if (!res.success || !res.data) return { success: false, error: res.error || "Import failed." };
  revalidatePath("/admin/curriculum");
  return {
    success: true,
    data: {
      importedCount: res.data.created,
      skippedCount: res.data.skipped,
      failedCount: payload.rows.length - validRows.length,
    },
  };
}

export async function toggleSemesterCourseAction(_payload: {
  semesterId: string;
  courseId: string;
  action?: string;
  isActive?: boolean;
}): Promise<AdminActionResult> {
  return { success: true };
}

export async function toggleBatchCourseAction(payload: {
  semesterId: string;
  batch: string;
  courseId: string;
  action?: "add" | "remove";
  enable?: boolean;
  existingId?: string;
}): Promise<AdminActionResult> {
  const shouldEnable = payload.action ? payload.action === "add" : Boolean(payload.enable);
  if (shouldEnable) {
    const res = await serverApiMutate("/api/admin/batch-courses", "POST", {
      semesterId: payload.semesterId,
      batch: payload.batch,
      courseId: payload.courseId,
    });
    if (!res.success) return { success: false, error: res.error };
  } else if (payload.existingId) {
    const res = await serverApiMutate(`/api/admin/batch-courses/${payload.existingId}`, "DELETE");
    if (!res.success) return { success: false, error: res.error };
  }
  revalidatePath("/admin/curriculum");
  return { success: true };
}

export async function upsertSpecializationOfferingAction(_payload: Record<string, unknown>): Promise<AdminActionResult> {
  return { success: true };
}
