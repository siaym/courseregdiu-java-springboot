import { AppShell } from "@/components/shell/app-shell";
import { AcademicHistoryView } from "@/components/student/academic-history-view";
import { requireBackendStudent, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { BackendRegistrationApplication, BackendStudentDashboard } from "@/lib/api/student";
import type { StudentAcademicTermRecord } from "@/lib/student/student-data-service";

export default async function StudentHistoryPage() {
  const { token, user } = await requireBackendStudent("/student/history");
  const [dashboard, applications] = await Promise.all([
    serverApiGet<BackendStudentDashboard>("/api/student/dashboard", token),
    serverApiGet<BackendRegistrationApplication[]>("/api/student/applications", token),
  ]);

  const profile = toProfileRow(dashboard?.profile || user);
  const semesterLabel = dashboard?.activeSemester?.label || "Active Semester";

  const history: StudentAcademicTermRecord[] = (applications || [])
    .filter((app) => app.status === "approved")
    .map((app) => ({
      registrationId: app.id,
      semesterId: app.semesterId,
      semesterLabel: app.semesterLabel,
      year: new Date(app.reviewedAt || app.submittedAt || Date.now()).getFullYear(),
      season: "spring",
      approvedAt: app.reviewedAt,
      totalCredits: app.totalCredits,
      courses: app.items.map((item) => ({
        courseCode: item.courseCode,
        courseTitle: item.courseTitle,
        credits: item.credits,
        sectionName: item.sectionName,
        courseType: item.courseType,
      })),
    }));

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={semesterLabel}
    >
      <AcademicHistoryView profile={profile} terms={history} />
    </AppShell>
  );
}
