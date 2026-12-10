import { AppShell } from "@/components/shell/app-shell";
import { RegistrationTrackingView } from "@/components/student/registration-tracking-view";
import { requireBackendStudent, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toPaymentClearanceRecord, toProfileRow } from "@/lib/api/mappers";
import type { BackendStudentDashboard } from "@/lib/api/student";
import type { StudentRegistrationDetail } from "@/lib/student/student-data-service";

export default async function StudentTrackingPage() {
  const { token, user } = await requireBackendStudent("/student/tracking");
  const dashboard = await serverApiGet<BackendStudentDashboard>("/api/student/dashboard", token);

  const profile = toProfileRow(dashboard?.profile || user);
  const semesterLabel = dashboard?.activeSemester?.label || "Active Semester";

  const registration: StudentRegistrationDetail | null = dashboard?.currentRegistration
    ? {
        id: dashboard.currentRegistration.id,
        semesterId: dashboard.currentRegistration.semesterId,
        semesterLabel: dashboard.currentRegistration.semesterLabel,
        status: dashboard.currentRegistration.status,
        previousSection: dashboard.currentRegistration.previousSection,
        desiredSection: dashboard.currentRegistration.desiredSection,
        referenceId: dashboard.currentRegistration.paymentReference,
        submittedAt: dashboard.currentRegistration.submittedAt,
        reviewedAt: dashboard.currentRegistration.reviewedAt,
        advisorNotes: dashboard.currentRegistration.advisorNotes,
        totalCredits: dashboard.currentRegistration.totalCredits,
        generalCourseCount: dashboard.currentRegistration.generalCourseCount,
        retakeCourseCount: dashboard.currentRegistration.retakeCourseCount,
        courses: dashboard.currentRegistration.items.map((item) => ({
          itemId: item.itemId,
          courseId: item.courseId,
          courseCode: item.courseCode,
          courseTitle: item.courseTitle,
          credits: item.credits,
          sectionId: item.sectionId || item.itemId,
          sectionName: item.sectionName,
          room: item.room,
          instructorName: item.instructorName,
          schedule: item.schedule || [],
          courseType: item.courseType,
          itemStatus: item.itemStatus,
        })),
      }
    : null;

  const paymentClearance = toPaymentClearanceRecord(dashboard, profile);

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={semesterLabel}
    >
      <RegistrationTrackingView
        profile={profile}
        semesterLabel={semesterLabel}
        registration={registration}
        assignedAdvisor={dashboard?.assignedAdvisor || null}
        paymentClearance={paymentClearance}
      />
    </AppShell>
  );
}
