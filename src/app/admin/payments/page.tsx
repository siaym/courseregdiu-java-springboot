import { AppShell } from "@/components/shell/app-shell";
import { AdminPaymentClearanceView } from "@/components/admin/admin-payment-clearance-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toPaymentClearanceRecords } from "@/lib/api/admin-mappers";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { AdminDashboardStats } from "@/lib/api/admin";

export default async function AdminPaymentsPage() {
  const { token, user } = await requireBackendAdmin("/admin/payments");
  const [payments, stats] = await Promise.all([
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/payments", token),
    serverApiGet<AdminDashboardStats>("/api/admin/dashboard", token),
  ]);

  const profile = toProfileRow(user);
  const semesterId = stats?.activeSemester?.id || "";

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <AdminPaymentClearanceView
        initialRecords={toPaymentClearanceRecords(payments || [])}
        initialAudit={[]}
        semesterId={semesterId}
      />
    </AppShell>
  );
}
