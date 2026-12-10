import { AppShell } from "@/components/shell/app-shell";
import { SemesterManagementView, type SemesterWithStats } from "@/components/admin/semester-management-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { SemesterRow } from "@/lib/admin/admin-service";

export default async function AdminSemestersPage() {
  const { token, user } = await requireBackendAdmin("/admin/semesters");
  const rawSemesters = await serverApiGet<Array<Record<string, unknown>>>("/api/admin/semesters", token);
  const now = new Date().toISOString();
  const profile = toProfileRow(user);

  const semesters: SemesterWithStats[] = (rawSemesters || []).map((s) => ({
    id: String(s.id),
    year: Number(s.year) || 2027,
    season: String(s.season || "spring") as SemesterRow["season"],
    name: String(s.name || s.label || "Spring 2027"),
    code: null,
    is_active: Boolean(s.isActive),
    is_archived: false,
    registration_starts_at: (s.registrationStartsAt as string | null) || null,
    registration_ends_at: (s.registrationEndsAt as string | null) || null,
    created_at: now,
    assignmentCount: 0,
    paymentCount: 0,
    courseConfigCount: 0,
  }));

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <SemesterManagementView semesters={semesters} />
    </AppShell>
  );
}
