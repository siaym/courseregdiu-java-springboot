import { AppShell } from "@/components/shell/app-shell";
import { AdminRegistrationsView, type AdminRegistrationRecord } from "@/components/admin/admin-registrations-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { BackendRegistrationApplication } from "@/lib/api/student";

export default async function AdminRegistrationsPage({
  searchParams,
}: {
  searchParams?: Promise<{ semester?: string }> | { semester?: string };
}) {
  const { token, user } = await requireBackendAdmin("/admin/registrations");
  const resolvedParams = searchParams ? await searchParams : {};

  const [semesters, registrations] = await Promise.all([
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/semesters", token),
    serverApiGet<BackendRegistrationApplication[]>("/api/admin/registrations", token),
  ]);

  const profile = toProfileRow(user);
  const semList = (semesters || []).map((s) => ({
    id: String(s.id),
    label: String(s.label || s.name || "Spring 2027"),
    isActive: Boolean(s.isActive),
  }));

  const selectedSemesterId =
    resolvedParams.semester || semList.find((s) => s.isActive)?.id || semList[0]?.id || "";
  const selectedSemesterLabel =
    semList.find((s) => s.id === selectedSemesterId)?.label || "Active Semester";

  const records: AdminRegistrationRecord[] = (registrations || [])
    .filter((r) => !selectedSemesterId || r.semesterId === selectedSemesterId)
    .map((r) => ({
      id: r.id,
      studentId: r.studentId,
      studentName: r.studentName,
      studentDiuId: r.studentDiuId || "",
      studentEmail: r.studentEmail || "",
      studentBatch: r.studentBatch || "",
      studentDepartment: r.studentDepartment || "CSE",
      semesterId: r.semesterId,
      semesterLabel: r.semesterLabel,
      status: r.status,
      previousSection: r.previousSection || "",
      desiredSection: r.desiredSection || "",
      submittedAt: r.submittedAt,
      reviewedAt: r.reviewedAt,
      advisorName: null,
      advisorNotes: r.advisorNotes,
      paymentCleared: r.paymentCleared,
      paymentReference: r.paymentReference,
      totalCredits: Number(r.totalCredits) || 0,
      courseCount: r.items.length,
      courses: r.items.map((it) => ({
        code: it.courseCode,
        title: it.courseTitle,
        credits: Number(it.credits) || 0,
        courseType: it.courseType,
        sectionName: it.sectionName,
      })),
    }));

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <AdminRegistrationsView
        semesters={semList}
        selectedSemesterId={selectedSemesterId}
        records={records}
      />
    </AppShell>
  );
}
