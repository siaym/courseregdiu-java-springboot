import { AppShell } from "@/components/shell/app-shell";
import { StudentProfileView } from "@/components/student/student-profile-view";
import { requireBackendStudent, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { BackendStudentDashboard } from "@/lib/api/student";

export default async function StudentProfilePage() {
  const { token, user } = await requireBackendStudent("/student/profile");
  const dashboard = await serverApiGet<BackendStudentDashboard>("/api/student/dashboard", token);

  const profile = toProfileRow(dashboard?.profile || user);
  const semesterLabel = dashboard?.activeSemester?.label || "Active Semester";

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={semesterLabel}
    >
      <StudentProfileView
        profile={profile}
        assignedAdvisor={dashboard?.assignedAdvisor || null}
        authorizedEmails={[{ email: profile.email, emailType: "primary_diu" }]}
        semesterLabel={semesterLabel}
      />
    </AppShell>
  );
}
