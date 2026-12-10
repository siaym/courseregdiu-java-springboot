import { apiRequest } from "@/lib/api/client";
import type { BackendScheduleSlot } from "@/lib/api/student";

export interface BackendSectionDto {
  id: string;
  courseId: string;
  semesterId: string;
  sectionName: string;
  capacity: number;
  enrolledCount: number;
  room: string | null;
  instructorName: string | null;
  schedule: BackendScheduleSlot[];
}

export interface BackendCourseDto {
  id: string;
  code: string;
  title: string;
  credits: number;
  departmentCode: string;
  category: string;
  theoryCredits: number | null;
  labCredits: number | null;
  specializationGroup: string | null;
  description: string | null;
  eligibleForBatch: boolean;
  sections: BackendSectionDto[];
}

export async function fetchCourses(params: {
  semesterId?: string;
  batch?: string;
  query?: string;
  category?: string;
  eligibleOnly?: boolean;
} = {}): Promise<BackendCourseDto[]> {
  const search = new URLSearchParams();
  if (params.semesterId) search.set("semesterId", params.semesterId);
  if (params.batch) search.set("batch", params.batch);
  if (params.query) search.set("query", params.query);
  if (params.category) search.set("category", params.category);
  if (params.eligibleOnly !== undefined) search.set("eligibleOnly", String(params.eligibleOnly));
  const qs = search.toString() ? `?${search.toString()}` : "";
  const res = await apiRequest<BackendCourseDto[]>(`/api/courses${qs}`);
  return res.data;
}
