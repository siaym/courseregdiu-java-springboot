import { AppShell } from "@/components/shell/app-shell";
import { AuditLogsView } from "@/components/admin/audit-logs-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toAuditLogRow } from "@/lib/api/admin-mappers";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { AdminDashboardStats } from "@/lib/api/admin";

export default async function AdminAuditPage() {
  const { token, user } = await requireBackendAdmin("/admin/audit");
  const rawLogs = await serverApiGet<AdminDashboardStats["recentAuditLogs"]>("/api/admin/audit", token);

  const profile = toProfileRow(user);
  const logs = (rawLogs || []).map(toAuditLogRow);

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <AuditLogsView logs={logs} />
    </AppShell>
  );
}
