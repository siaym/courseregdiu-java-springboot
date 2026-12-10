"use server";

import { revalidatePath } from "next/cache";
import { serverApiMutate } from "@/lib/api/server-client";
import type { AdminActionResult } from "@/app/admin/actions";

export async function createBatchAction(payload: {
  batchLabel: string;
  batchNumber?: string;
  departmentCode: string;
  isActive?: boolean;
}): Promise<AdminActionResult> {
  const res = await serverApiMutate("/api/admin/batches", "POST", {
    code: payload.batchNumber || payload.batchLabel,
    name: payload.batchLabel,
    departmentCode: payload.departmentCode || "CSE",
  });
  if (!res.success) return { success: false, error: res.error || "Failed to create batch." };
  revalidatePath("/admin/batches");
  return { success: true };
}

export async function updateBatchAction(payload: {
  id: string;
  batchLabel?: string;
  isActive?: boolean;
}): Promise<AdminActionResult> {
  const res = await serverApiMutate(`/api/admin/batches/${payload.id}`, "PATCH", {
    name: payload.batchLabel,
    active: payload.isActive,
  });
  if (!res.success) return { success: false, error: res.error || "Failed to update batch." };
  revalidatePath("/admin/batches");
  return { success: true };
}

export async function toggleBatchActiveAction(payload: {
  id: string;
  isActive: boolean;
  reason?: string;
}): Promise<AdminActionResult> {
  const res = await serverApiMutate(`/api/admin/batches/${payload.id}`, "PATCH", {
    active: payload.isActive,
  });
  if (!res.success) return { success: false, error: res.error || "Failed to toggle batch." };
  revalidatePath("/admin/batches");
  return { success: true };
}
