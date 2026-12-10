import { AppShell } from "@/components/shell/app-shell";
import { AdminDashboardView } from "@/components/admin/admin-dashboard-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toAdminOverviewData } from "@/lib/api/admin-mappers";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { AdminDashboardStats } from "@/lib/api/admin";

export default async function AdminPage() {
  const { token, user } = await requireBackendAdmin("/admin");

  const [stats, semesters, students, settings] = await Promise.all([
    serverApiGet<AdminDashboardStats>("/api/admin/dashboard", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/semesters", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/students", token),
    serverApiGet<{ emailAuthEnabled: boolean; demoBypassEnabled: boolean }>("/api/admin/settings", token),
  ]);

  const profile = toProfileRow(user);
  const overview = toAdminOverviewData(stats, semesters || [], students || []);
  const systemSettings = {
    emailAuthEnabled: settings?.emailAuthEnabled ?? true,
    demoBypassEnabled: settings?.demoBypassEnabled ?? false,
    updatedAt: new Date().toISOString(),
    updatedBy: profile.id,
  };

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <AdminDashboardView overview={overview} systemSettings={systemSettings} />
    </AppShell>
  );
}
