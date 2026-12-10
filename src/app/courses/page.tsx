import { AppShell } from "@/components/shell/app-shell";
import { UnifiedCoursesWorkspace } from "@/components/student/unified-courses-workspace";
import { requireBackendStudent, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toPaymentClearanceRecord, toProfileRow } from "@/lib/api/mappers";
import type { BackendCourseDto } from "@/lib/api/courses";
import type { BackendStudentDashboard } from "@/lib/api/student";
import type { ExtendedCourse } from "@/lib/mock/data";
import type { StudentRegistrationDetail } from "@/lib/student/student-data-service";

export interface StudentSemesterOption {
  id: string;
  label: string;
  isActive: boolean;
}

export default async function CoursesPage() {
  const { token, user } = await requireBackendStudent("/courses");

  const [dashboard, semesters, allCourses] = await Promise.all([
    serverApiGet<BackendStudentDashboard>("/api/student/dashboard", token),
    serverApiGet<
      Array<{
        id: string;
        label: string;
        isActive: boolean;
      }>
    >("/api/courses/semesters", token),
    serverApiGet<BackendCourseDto[]>(
      `/api/courses?batch=${encodeURIComponent(user.batch || "60")}`,
      token
    ),
  ]);

  const profile = toProfileRow(dashboard?.profile || user);
  const activeSemesterId = dashboard?.activeSemester?.id || "";
  const activeSemesterName = dashboard?.activeSemester?.label || "Active Semester";
  const registrationWindowLabel = dashboard?.registrationWindowLabel || "Open for Registration";
  const semesterOptions: StudentSemesterOption[] = (semesters || []).map((s) => ({
    id: s.id,
    label: s.label,
    isActive: s.isActive,
  }));

  const mapCourseRow = (c: BackendCourseDto): ExtendedCourse => ({
    id: c.id,
    code: c.code,
    title: c.title,
    credits: c.credits,
    department_code: c.departmentCode,
    prerequisite_codes: [],
    syllabus_url: null,
    category: (c.category as ExtendedCourse["category"]) || "Core",
    theory_credits: c.theoryCredits,
    lab_credits: c.labCredits,
    specialization_group: c.specializationGroup,
    description: c.description,
    is_active: true,
    created_at: new Date().toISOString(),
  });

  const catalogCourses = (allCourses || []).map(mapCourseRow);
  const eligibleCourses = (allCourses || []).filter((c) => c.eligibleForBatch).map(mapCourseRow);
  const initialCourses = eligibleCourses.length > 0 ? eligibleCourses : catalogCourses;

  const existingRegistration = dashboard?.currentRegistration
    ? {
        id: dashboard.currentRegistration.id,
        status: dashboard.currentRegistration.status,
        previous_section: dashboard.currentRegistration.previousSection || "",
        desired_section: dashboard.currentRegistration.desiredSection || "",
        reference_id: dashboard.currentRegistration.paymentReference || "",
        submitted_at: dashboard.currentRegistration.submittedAt || "",
        totalCredits: Number(dashboard.currentRegistration.totalCredits) || 0,
        generalCourseCount: dashboard.currentRegistration.generalCourseCount,
        retakeCourseCount: dashboard.currentRegistration.retakeCourseCount,
        courses: dashboard.currentRegistration.items.map((item) => ({
          courseId: item.courseId,
          courseCode: item.courseCode,
          courseTitle: item.courseTitle,
          credits: Number(item.credits) || 0,
          sectionId: item.sectionId || "",
          sectionName: item.sectionName,
          courseType: item.courseType,
        })),
      }
    : null;

  const paymentClearance = toPaymentClearanceRecord(dashboard, profile);

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={activeSemesterName}
    >
      <UnifiedCoursesWorkspace
        eligibleCourses={initialCourses}
        allCatalogCourses={catalogCourses}
        semesters={semesterOptions}
        activeSemesterId={activeSemesterId}
        studentBatch={profile.batch || "60"}
        activeSemesterName={activeSemesterName}
        registrationWindowLabel={registrationWindowLabel}
        initialProfile={profile}
        initialActiveRegistration={existingRegistration}
        paymentClearance={paymentClearance}
      />
    </AppShell>
  );
}
