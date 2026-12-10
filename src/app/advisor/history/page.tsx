import { AppShell } from "@/components/shell/app-shell";
import { AdvisingHistoryView } from "@/components/advisor/advising-history-view";
import { requireBackendAdvisor, serverApiGet } from "@/lib/api/server-client";
import { toAdvisorHistoryRecords, toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { BackendAdvisorQueue } from "@/lib/api/advisor";

export default async function AdvisingHistoryPage() {
  const { token, user } = await requireBackendAdvisor("/advisor/history");
  const queue = await serverApiGet<BackendAdvisorQueue>("/api/advisor/applications", token);
  if (!queue) {
    throw new Error("Unable to load advising history from backend.");
  }

  const profile = toProfileRow(queue.advisor || user);
  const records = toAdvisorHistoryRecords(queue);
  const semLabel = queue.selectedSemester.label;

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={semLabel}
    >
      <AdvisingHistoryView advisorName={profile.full_name} semesterLabel={semLabel} records={records} />
    </AppShell>
  );
}
