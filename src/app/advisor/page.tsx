import { AppShell } from "@/components/shell/app-shell";
import { AdvisorDashboardView } from "@/components/advisor/advisor-dashboard-view";
import { requireBackendAdvisor, serverApiGet } from "@/lib/api/server-client";
import { toAdvisorQueueData, toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { BackendAdvisorQueue } from "@/lib/api/advisor";

export default async function AdvisorPage() {
  const { token, user } = await requireBackendAdvisor("/advisor");
  const queue = await serverApiGet<BackendAdvisorQueue>("/api/advisor/applications", token);
  if (!queue) {
    throw new Error("Unable to load advisor dashboard data from backend.");
  }

  const profile = toProfileRow(queue.advisor || user);
  const queueData = toAdvisorQueueData(queue);
  const semLabel = queue.selectedSemester.label;

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={semLabel}
    >
      <AdvisorDashboardView profile={profile} data={queueData} semesterLabel={semLabel} />
    </AppShell>
  );
}
