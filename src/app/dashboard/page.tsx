import { AppShell } from "@/components/shell/app-shell";
import { StudentHomeView, type AssignedAdvisorSummary } from "@/components/student/student-home-view";
import { requireBackendStudent, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toPaymentClearanceRecord, toProfileRow } from "@/lib/api/mappers";
import type { BackendStudentDashboard } from "@/lib/api/student";
import type { RegistrationStatus } from "@/types/database";

export default async function DashboardPage() {
  const { token, user } = await requireBackendStudent("/dashboard");
  const dashboard = await serverApiGet<BackendStudentDashboard>("/api/student/dashboard", token);

  const profile = toProfileRow(dashboard?.profile || user);
  const activeSemesterId = dashboard?.activeSemester?.id || "";
  const activeSemesterLabel = dashboard?.activeSemester?.label || "No Active Semester";
  const registrationWindowLabel = dashboard?.registrationWindowLabel || "Schedule pending";
  const registrationStatus = (dashboard?.registrationStatus || "not_submitted") as
    | RegistrationStatus
    | "not_submitted";
  const assignedAdvisor: AssignedAdvisorSummary | null = dashboard?.assignedAdvisor || null;

  const paymentClearance = toPaymentClearanceRecord(dashboard, profile);

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={activeSemesterLabel}
    >
      <StudentHomeView
        profile={profile}
        activeSemesterLabel={activeSemesterLabel}
        registrationWindowLabel={registrationWindowLabel}
        registrationStatus={registrationStatus}
        assignedAdvisor={assignedAdvisor}
        paymentClearance={paymentClearance}
      />
    </AppShell>
  );
}
