import type { AdminDashboardStats } from "@/lib/api/admin";
import type {
  AdminAuditLogRow,
  AdminOverviewData,
  AdvisorDirectoryItem,
  BatchDirectoryItem,
  RegisteredStudentItem,
  SemesterRow,
} from "@/lib/admin/admin-service";
import type { PaymentClearanceRecord } from "@/lib/payment/payment-service";

export function toAdminOverviewData(
  stats: AdminDashboardStats | null,
  semesters: Array<Record<string, unknown>> = [],
  students: Array<Record<string, unknown>> = []
): AdminOverviewData {
  const now = new Date().toISOString();
  const semRows: SemesterRow[] = semesters.map((s) => ({
    id: String(s.id),
    year: Number(s.year) || 2027,
    season: (String(s.season || "spring") as SemesterRow["season"]),
    name: String(s.name || s.label || "Spring 2027"),
    code: null,
    is_active: Boolean(s.isActive),
    is_archived: false,
    registration_starts_at: (s.registrationStartsAt as string | null) || null,
    registration_ends_at: (s.registrationEndsAt as string | null) || null,
    created_at: now,
  }));

  const activeSem = semRows.find((s) => s.is_active) || semRows[0] || null;
  const assignedCount = students.filter((s) => Boolean(s.advisorId)).length;
  const unassignedCount = students.length - assignedCount;

  return {
    available: true,
    semesters: semRows,
    selectedSemester: activeSem,
    activeSemester: activeSem,
    metrics: {
      totalStudents: stats?.totalStudents ?? students.length,
      totalActiveAdvisors: stats?.totalAdvisors ?? 0,
      totalAssignments: assignedCount,
      unassignedStudents: unassignedCount,
      conflictingAssignments: 0,
      pendingApplications: stats?.pendingRegistrations ?? 0,
      approvedApplications: stats?.approvedRegistrations ?? 0,
      rejectedApplications: stats?.rejectedRegistrations ?? 0,
      paymentBreakdown: null,
    },
    recentImports: [],
    recentAuditLogs: (stats?.recentAuditLogs || []).map(toAuditLogRow),
  };
}

export function toAuditLogRow(log: AdminDashboardStats["recentAuditLogs"][number]): AdminAuditLogRow {
  return {
    id: log.id,
    actor_id: null,
    actor_role: "admin",
    action: log.action,
    entity_type: log.entityType,
    entity_id: log.entityId,
    reason: log.reason,
    before_data: null,
    after_data: {
      actorEmail: log.actorEmail,
      details: log.details,
    },
    import_batch_id: null,
    created_at: log.createdAt,
  };
}

export function toAdvisorDirectoryItems(
  advisors: Array<Record<string, unknown>>,
  students: Array<Record<string, unknown>>
): AdvisorDirectoryItem[] {
  const now = new Date().toISOString();
  return advisors.map((a) => {
    const id = String(a.id);
    const assigned = students.filter((s) => String(s.advisorId || "") === id);
    const batches = Array.from(new Set(assigned.map((s) => String(s.batch || "")).filter(Boolean)));
    return {
      id,
      profile_id: id,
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
      authLinked: true,
      assignedStudentCount: assigned.length,
      assignmentRuleCount: 0,
      assignedBatches: batches,
      assignedSemesterIds: [],
      searchableRanges: [],
      searchableStudentDiuIds: assigned.map((s) => String(s.studentId || "")).filter(Boolean),
    };
  });
}

export function toBatchDirectoryItems(
  batches: Array<Record<string, unknown>>,
  students: Array<Record<string, unknown>>
): BatchDirectoryItem[] {
  const now = new Date().toISOString();
  return batches.map((b) => {
    const code = String(b.code || "");
    const batchStudents = students.filter((s) => String(s.batch || "") === code);
    const assigned = batchStudents.filter((s) => Boolean(s.advisorId));
    const advisorIds = new Set(assigned.map((s) => String(s.advisorId)));
    return {
      id: String(b.id),
      batch_code: code,
      batch_number: code,
      batch_label: String(b.name || `Batch ${code}`),
      department_code: String(b.departmentCode || "CSE"),
      is_active: b.isActive !== false,
      metadata: {},
      created_at: now,
      updated_at: now,
      studentCount: batchStudents.length,
      assignedStudentCount: assigned.length,
      advisorCount: advisorIds.size,
      eligibleSemesterNames: [],
    };
  });
}

export function toRegisteredStudentItems(students: Array<Record<string, unknown>>): RegisteredStudentItem[] {
  return students.map((s) => ({
    id: String(s.id),
    full_name: (s.fullName as string | null) || null,
    email: String(s.email || ""),
    diu_id: (s.studentId as string | null) || null,
    batch: (s.batch as string | null) || null,
    department_code: (s.department as string | null) || "CSE",
    advisorName: (s.advisorName as string | null) || null,
    isAssigned: Boolean(s.advisorId),
  }));
}

export function toPaymentClearanceRecords(payments: Array<Record<string, unknown>>): PaymentClearanceRecord[] {
  const now = new Date().toISOString();
  return payments.map((p) => ({
    id: String(p.id),
    studentId: String(p.studentId),
    studentName: String(p.studentName || ""),
    studentDiuId: String(p.studentDiuId || ""),
    studentBatch: String(p.studentBatch || ""),
    semesterId: String(p.semesterId),
    status: String(p.status || "awaiting_verification") as PaymentClearanceRecord["status"],
    referenceCode: (p.referenceCode as string | null) || null,
    notes: (p.notes as string | null) || null,
    verifiedBy: null,
    verifiedAt: (p.verifiedAt as string | null) || null,
    createdAt: now,
    updatedAt: now,
  }));
}
