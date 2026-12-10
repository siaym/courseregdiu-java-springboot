import { AppShell } from "@/components/shell/app-shell";
import { AdvisorManagementView } from "@/components/admin/advisor-management-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toAdvisorDirectoryItems } from "@/lib/api/admin-mappers";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { DepartmentRow, SemesterRow } from "@/lib/admin/admin-service";

export default async function AdminAdvisorsPage() {
  const { token, user } = await requireBackendAdmin("/admin/advisors");
  const [advisors, students, departments, semesters] = await Promise.all([
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/advisors", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/students", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/departments", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/semesters", token),
  ]);

  const now = new Date().toISOString();
  const profile = toProfileRow(user);
  const deptRows: DepartmentRow[] = (departments || []).map((d) => ({
    id: String(d.id),
    code: String(d.code),
    name: String(d.name),
    faculty: String(d.faculty),
    created_at: now,
  }));
  const semRows: SemesterRow[] = (semesters || []).map((s) => ({
    id: String(s.id),
    year: Number(s.year) || 2027,
    season: String(s.season || "spring") as SemesterRow["season"],
    name: String(s.name || s.label || "Spring 2027"),
    code: null,
    is_active: Boolean(s.isActive),
    is_archived: false,
    registration_starts_at: null,
    registration_ends_at: null,
    created_at: now,
  }));

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <AdvisorManagementView
        available={true}
        initialAdvisors={toAdvisorDirectoryItems(advisors || [], students || [])}
        departments={deptRows}
        semesters={semRows}
      />
    </AppShell>
  );
}
