import { AppShell } from "@/components/shell/app-shell";
import { RosterImportWizard } from "@/components/admin/roster-import-wizard";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { DepartmentRow, SemesterRow } from "@/lib/admin/admin-service";

export default async function AdminImportPage() {
  const { token, user } = await requireBackendAdmin("/admin/import");
  const [semesters, departments] = await Promise.all([
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/semesters", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/departments", token),
  ]);

  const now = new Date().toISOString();
  const profile = toProfileRow(user);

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

  const deptRows: DepartmentRow[] = (departments || []).map((d) => ({
    id: String(d.id),
    code: String(d.code),
    name: String(d.name),
    faculty: String(d.faculty),
    created_at: now,
  }));

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <RosterImportWizard semesters={semRows} departments={deptRows} recentImports={[]} />
    </AppShell>
  );
}
