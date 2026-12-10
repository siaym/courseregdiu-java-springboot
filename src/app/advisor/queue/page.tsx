import { AppShell } from "@/components/shell/app-shell";
import { AdvisorQueueView } from "@/components/advisor/advisor-queue-view";
import { requireBackendAdvisor, serverApiGet } from "@/lib/api/server-client";
import { toAdvisorQueueData, toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { BackendAdvisorQueue } from "@/lib/api/advisor";

export default async function AdvisorQueuePage() {
  const { token, user } = await requireBackendAdvisor("/advisor/queue");
  const queue = await serverApiGet<BackendAdvisorQueue>("/api/advisor/applications", token);
  if (!queue) {
    throw new Error("Unable to load advisor queue data from backend.");
  }

  const profile = toProfileRow(queue.advisor || user);
  const initialData = toAdvisorQueueData(queue);
  const semLabel = queue.selectedSemester.label;

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={semLabel}
    >
      <AdvisorQueueView initialData={initialData} />
    </AppShell>
  );
}
