import { AppShell } from "@/components/shell/app-shell";
import { StudentAssignmentsView } from "@/components/admin/student-assignments-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { StudentAssignmentOverviewRow } from "@/app/admin/assignments/actions";
import type { AdvisorProfileRow, DepartmentRow, SemesterRow } from "@/lib/admin/admin-service";

export default async function AdminAssignmentsPage({
  searchParams,
}: {
  searchParams?: Promise<{ semester?: string }> | { semester?: string };
}) {
  const { token, user } = await requireBackendAdmin("/admin/assignments");
  const resolved = searchParams ? await searchParams : {};

  const [semesters, departments, advisors, students] = await Promise.all([
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/semesters", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/departments", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/advisors", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/students", token),
  ]);

  const now = new Date().toISOString();
  const profile = toProfileRow(user);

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

  const selectedSemesterId = resolved.semester || semRows.find((s) => s.is_active)?.id || semRows[0]?.id || "";

  const deptRows: DepartmentRow[] = (departments || []).map((d) => ({
    id: String(d.id),
    code: String(d.code),
    name: String(d.name),
    faculty: String(d.faculty),
    created_at: now,
  }));

  const advRows: AdvisorProfileRow[] = (advisors || []).map((a) => ({
    id: String(a.id),
    profile_id: String(a.id),
    employee_id: (a.facultyId as string | null) || null,
    full_name: String(a.fullName || ""),
    email: String(a.email || ""),
    phone: (a.phone as string | null) || null,
    department_code: String(a.department || "CSE"),
    designation: (a.designation as string | null) || null,
    room_number: (a.roomNumber as string | null) || null,
    schedule: (a.schedule as string | null) || null,
    is_active: a.active !== false,
    created_by: null,
    created_at: now,
    updated_at: now,
  }));

  const rows: StudentAssignmentOverviewRow[] = (students || []).map((s) => ({
    studentId: String(s.id),
    diuId: (s.studentId as string | null) || null,
    studentName: String(s.fullName || ""),
    studentEmail: String(s.email || ""),
    batch: (s.batch as string | null) || null,
    departmentCode: (s.department as string | null) || "CSE",
    assignmentId: s.advisorId ? String(s.id) : null,
    advisorProfileId: (s.advisorId as string | null) || null,
    advisorName: (s.advisorName as string | null) || null,
    advisorEmail: null,
    semesterId: selectedSemesterId,
    assignmentSource: s.advisorId ? "admin_rule" : null,
    assignmentRuleType: s.advisorId ? "range" : null,
    sourceRangeRaw: null,
    assignmentStatus: s.advisorId ? "assigned" : "unassigned",
    lastUpdated: now,
    updatedByName: "System",
  }));

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <StudentAssignmentsView
        available={true}
        semesters={semRows}
        selectedSemesterId={selectedSemesterId}
        departments={deptRows}
        advisors={advRows}
        rows={rows}
      />
    </AppShell>
  );
}
