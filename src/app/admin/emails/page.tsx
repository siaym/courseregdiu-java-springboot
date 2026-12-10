import { AppShell } from "@/components/shell/app-shell";
import { AdminEmailManagementView } from "@/components/admin/admin-email-management-view";
import { requireBackendAdmin, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { AuthorizedEmailRow } from "@/lib/mock/data";

export default async function AdminEmailsPage() {
  const { token, user } = await requireBackendAdmin("/admin/emails");
  const [students, authorizedEmails] = await Promise.all([
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/students", token),
    serverApiGet<Array<Record<string, unknown>>>("/api/admin/emails", token),
  ]);

  const now = new Date().toISOString();
  const profile = toProfileRow(user);

  const studentList = (students || []).map((s) => ({
    profileId: String(s.id),
    fullName: String(s.fullName || ""),
    diuId: String(s.studentId || ""),
    primaryEmail: String(s.email || ""),
    batch: String(s.batch || ""),
    department: String(s.department || "CSE"),
  }));

  const emailRows: AuthorizedEmailRow[] = (authorizedEmails || []).map((e) => ({
    id: String(e.id),
    profile_id: String(e.userId),
    auth_user_id: String(e.userId),
    email: String(e.email),
    email_type: String(e.emailType || "alternative_personal") as AuthorizedEmailRow["email_type"],
    is_active: Boolean(e.isActive),
    authorized_by: null,
    authorized_at: String(e.authorizedAt || now),
    reason: (e.reason as string | null) || null,
    created_at: now,
    updated_at: now,
  }));

  return (
    <AppShell user={toAppShellUser(profile)} profile={profile}>
      <AdminEmailManagementView
        initialStudents={studentList}
        initialAuthorizedEmails={emailRows}
        initialAuditLog={[]}
      />
    </AppShell>
  );
}
