import { AppShell } from "@/components/shell/app-shell";
import { AdviseeRosterView } from "@/components/advisor/advisee-roster-view";
import { requireBackendAdvisor, serverApiGet } from "@/lib/api/server-client";
import { toAdvisorQueueData, toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { BackendAdvisorQueue } from "@/lib/api/advisor";

export default async function AdviseeRosterPage() {
  const { token, user } = await requireBackendAdvisor("/advisor/students");
  const queue = await serverApiGet<BackendAdvisorQueue>("/api/advisor/applications", token);
  if (!queue) {
    throw new Error("Unable to load advisee roster from backend.");
  }

  const profile = toProfileRow(queue.advisor || user);
  const data = toAdvisorQueueData(queue);
  const semLabel = queue.selectedSemester.label;

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={semLabel}
    >
      <AdviseeRosterView data={data} semesterLabel={semLabel} />
    </AppShell>
  );
}
