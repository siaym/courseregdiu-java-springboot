import { AppShell } from "@/components/shell/app-shell";
import { CurriculumManagementView } from "@/components/admin/curriculum-management-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { MasterCourseRow } from "@/app/admin/curriculum/actions";
import type { BatchRow, DepartmentRow, SemesterRow } from "@/lib/admin/admin-service";
import type { BackendCourseDto } from "@/lib/api/courses";

export default async function AdminCurriculumPage() {
  const { token, user } = await requireBackendAdmin("/admin/curriculum");
  const [courses, semesters, batches, departments, batchCourses] = await Promise.all([
    serverApiGet<BackendCourseDto[]>("/api/admin/courses", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/semesters", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/batches", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/departments", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/batch-courses", token),
  ]);

  const now = new Date().toISOString();
  const profile = toProfileRow(user);

  const courseRows: MasterCourseRow[] = (courses || []).map((c) => ({
    id: c.id,
    code: c.code,
    title: c.title,
    credits: c.credits,
    department_code: c.departmentCode,
    prerequisite_codes: [],
    syllabus_url: null,
    category: c.category,
    theory_credits: c.theoryCredits,
    lab_credits: c.labCredits,
    specialization_group: c.specializationGroup,
    description: c.description,
    is_active: c.eligibleForBatch,
    created_at: now,
  }));

  const semRows: SemesterRow[] = (semesters || []).map((s) => ({
    id: String(s.id),
    year: Number(s.year) || 2027,
    season: String(s.season || "spring") as SemesterRow["season"],
    name: String(s.name || s.label || "Spring 2027"),
    code: null,
    is_active: Boolean(s.isActive),
    is_archived: false,
    registration_starts_at: null,
    registration_ends_at: null,
    created_at: now,
  }));

  const batchRows: BatchRow[] = (batches || []).map((b) => ({
    id: String(b.id),
    batch_code: String(b.code),
    batch_number: String(b.code),
    batch_label: String(b.name),
    department_code: String(b.departmentCode || "CSE"),
    is_active: b.isActive !== false,
    metadata: {},
    created_at: now,
    updated_at: now,
  }));

  const deptRows: DepartmentRow[] = (departments || []).map((d) => ({
    id: String(d.id),
    code: String(d.code),
    name: String(d.name),
    faculty: String(d.faculty),
    created_at: now,
  }));

  const mappedBatchCourses = (batchCourses || []).map((bc) => ({
    id: String(bc.id),
    semester_id: String(bc.semesterId),
    batch: String(bc.batch),
    course_id: String(bc.courseId),
  }));

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <CurriculumManagementView
        available={true}
        courses={courseRows}
        semesters={semRows}
        batches={batchRows}
        departments={deptRows}
        semesterCourses={[]}
        batchCourses={mappedBatchCourses}
        specializationOfferings={[]}
        importHistory={[]}
      />
    </AppShell>
  );
}
