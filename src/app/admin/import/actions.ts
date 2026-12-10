"use server";

import { revalidatePath } from "next/cache";
import { serverApiMutate } from "@/lib/api/server-client";
import {
  inspectRosterWorkbook,
  parseRosterWorksheet,
  type ParsedRosterRow,
  type RosterColumnKey,
  type WorkbookInspectResult,
  type WorksheetParseResult,
} from "@/lib/import/roster-workbook-parser";
import type { AdminActionResult } from "@/app/admin/actions";

const MAX_FILE_BYTES = 10 * 1024 * 1024;

export type AssignmentStrategyMode = "range" | "batch" | "individual" | "advisors_only";
export type RosterCommitMode = "add_only" | "update_and_add" | "replace_batches";

export interface PreviewMatchedStudent {
  studentId: string;
  diuId: string | null;
  fullName: string;
  batch: string | null;
  targetAdvisorEmail: string;
  targetAdvisorName: string;
  sourceRowNumber: number;
  existingAdvisorName: string | null;
  hasExistingAssignment: boolean;
}

export interface RosterCommitPreview {
  advisorsToCreate: number;
  advisorsToUpdate: number;
  newAssignmentsCount: number;
  existingAssignmentsRetainedCount: number;
  overwrittenAssignmentsCount: number;
  conflictsCount: number;
  unmatchedIndividualIds: string[];
  blockingRowsCount: number;
  totalAffectedStudents: number;
  affectedBatches: string[];
  hasAllBatchRule: boolean;
  matchedStudents: PreviewMatchedStudent[];
}

function validateUploadFile(file: File | null): string | null {
  if (!file) return "Please select an .xlsx or .csv file.";
  if (file.size === 0) return "Uploaded file is empty.";
  if (file.size > MAX_FILE_BYTES) return "File size exceeds the 10 MB limit.";
  const lower = file.name.toLowerCase();
  if (!lower.endsWith(".xlsx") && !lower.endsWith(".csv")) {
    return "Unsupported file format. Only .xlsx and .csv files are accepted.";
  }
  return null;
}

export async function inspectRosterWorkbookAction(formData: FormData): Promise<AdminActionResult<WorkbookInspectResult>> {
  const file = formData.get("file") as File | null;
  const err = validateUploadFile(file);
  if (err || !file) return { success: false, error: err || "Invalid file." };
  const buffer = Buffer.from(await file.arrayBuffer());
  const data = await inspectRosterWorkbook(buffer, file.name);
  return { success: true, data };
}

export async function parseRosterWorksheetAction(formData: FormData): Promise<AdminActionResult<WorksheetParseResult>> {
  const file = formData.get("file") as File | null;
  const sheetName = String(formData.get("sheetName") || "");
  const rawMapping = JSON.parse(String(formData.get("columnMapping") || "{}")) as Record<RosterColumnKey, number | null>;
  const mapping: Partial<Record<RosterColumnKey, number>> = {};
  for (const [k, v] of Object.entries(rawMapping)) {
    if (typeof v === "number") mapping[k as RosterColumnKey] = v;
  }
  const err = validateUploadFile(file);
  if (err || !file) return { success: false, error: err || "Invalid file." };
  const buffer = Buffer.from(await file.arrayBuffer());
  const data = await parseRosterWorksheet(buffer, file.name, sheetName, mapping);
  return { success: true, data };
}

export async function previewRosterCommitAction(payload: {
  rows: ParsedRosterRow[];
  semesterId: string;
  departmentCode?: string;
  assignmentMode?: AssignmentStrategyMode;
  strategyMode?: AssignmentStrategyMode;
  commitMode?: RosterCommitMode;
}): Promise<AdminActionResult<RosterCommitPreview>> {
  const validRows = payload.rows.filter(
    (r) => !r.excluded && r.validationStatus !== "error" && r.validationStatus !== "duplicate"
  );
  const batches = Array.from(
    new Set(validRows.map((r) => r.batchNumber || r.batchLabel).filter(Boolean) as string[])
  );
  return {
    success: true,
    data: {
      advisorsToCreate: validRows.length,
      advisorsToUpdate: 0,
      newAssignmentsCount: validRows.length,
      existingAssignmentsRetainedCount: 0,
      overwrittenAssignmentsCount: 0,
      conflictsCount: 0,
      unmatchedIndividualIds: [],
      blockingRowsCount: payload.rows.length - validRows.length,
      totalAffectedStudents: validRows.length,
      affectedBatches: batches,
      hasAllBatchRule: validRows.some((r) => r.studentIdRangeRaw.trim().toLowerCase() === "all"),
      matchedStudents: [],
    },
  };
}

export async function commitRosterImportAction(payload: {
  rows: ParsedRosterRow[];
  semesterId: string;
  fileName?: string;
  worksheetName?: string;
  sourceWorksheet?: string;
  departmentCode?: string;
  assignmentMode?: AssignmentStrategyMode;
  strategyMode?: AssignmentStrategyMode;
  commitMode?: RosterCommitMode;
  replaceConfirmed?: boolean;
  allRuleConfirmed?: boolean;
  matchedStudents?: PreviewMatchedStudent[];
}): Promise<AdminActionResult<{
  importBatchId: string;
  advisorsProcessed: number;
  assignmentsCreated: number;
}>> {
  const rows = payload.rows
    .filter((r) => !r.excluded && r.email && (r.batchNumber || r.batchLabel) && r.studentIdRangeRaw)
    .map((r) => ({
      advisorName: r.advisorName,
      advisorEmail: r.email,
      department: payload.departmentCode || "CSE",
      batch: r.batchNumber || r.batchLabel,
      studentIdRange: r.studentIdRangeRaw,
    }));

  const res = await serverApiMutate<{ rulesCreated: number; studentsMatched: number }>("/api/admin/import/roster", "POST", {
    semesterId: payload.semesterId,
    rows,
  });
  if (!res.success || !res.data) return { success: false, error: res.error || "Roster import failed." };
  revalidatePath("/admin/import");
  revalidatePath("/admin/assignments");
  return {
    success: true,
    data: {
      importBatchId: `import-${Date.now()}`,
      advisorsProcessed: res.data.rulesCreated,
      assignmentsCreated: res.data.studentsMatched,
    },
  };
}
