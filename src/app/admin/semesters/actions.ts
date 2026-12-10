"use server";

import { revalidatePath } from "next/cache";
import { serverApiMutate } from "@/lib/api/server-client";
import type { AdminActionResult } from "@/app/admin/actions";

export async function createSemesterAction(payload: {
  code: string;
  name: string;
  year: number;
  season: string;
  isActive?: boolean;
  registrationStartsAt?: string | null;
  registrationEndsAt?: string | null;
}): Promise<AdminActionResult> {
  const res = await serverApiMutate("/api/admin/semesters", "POST", payload);
  if (!res.success) return { success: false, error: res.error || "Failed to create semester." };
  revalidatePath("/admin/semesters");
  return { success: true };
}

export async function setActiveSemesterAction(semesterId: string): Promise<AdminActionResult> {
  const res = await serverApiMutate(`/api/admin/semesters/${semesterId}/activate`, "PATCH");
  if (!res.success) return { success: false, error: res.error || "Failed to activate semester." };
  revalidatePath("/admin/semesters");
  return { success: true };
}

export async function archiveSemesterAction(semesterId: string): Promise<AdminActionResult> {
  const res = await serverApiMutate(`/api/admin/semesters/${semesterId}/archive`, "PATCH");
  if (!res.success) return { success: false, error: res.error || "Failed to archive semester." };
  revalidatePath("/admin/semesters");
  return { success: true };
}

export async function advanceToNextSemesterAction(): Promise<AdminActionResult> {
  const res = await serverApiMutate("/api/admin/semesters/advance", "POST", {});
  if (!res.success) return { success: false, error: res.error || "Failed to advance semester." };
  revalidatePath("/admin/semesters");
  return { success: true };
}
