import { AppShell } from "@/components/shell/app-shell";
import { BatchManagementView } from "@/components/admin/batch-management-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toBatchDirectoryItems, toRegisteredStudentItems } from "@/lib/api/admin-mappers";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { DepartmentRow } from "@/lib/admin/admin-service";

export default async function AdminBatchesPage() {
  const { token, user } = await requireBackendAdmin("/admin/batches");
  const [batches, students, departments] = await Promise.all([
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/batches", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/students", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/departments", token),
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

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <BatchManagementView
        available={true}
        initialBatches={toBatchDirectoryItems(batches || [], students || [])}
        students={toRegisteredStudentItems(students || [])}
        departments={deptRows}
      />
    </AppShell>
  );
}
