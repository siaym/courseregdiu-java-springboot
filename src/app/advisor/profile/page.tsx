import { AppShell } from "@/components/shell/app-shell";
import { AdvisorProfileView } from "@/components/advisor/advisor-profile-view";
import { requireBackendAdvisor, serverApiGet } from "@/lib/api/server-client";
import { toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { BackendAdvisorDashboard } from "@/lib/api/advisor";

export default async function AdvisorProfilePage() {
  const { token, user } = await requireBackendAdvisor("/advisor/profile");
  const dashboard = await serverApiGet<BackendAdvisorDashboard>("/api/advisor/dashboard", token);

  const profile = toProfileRow(dashboard?.profile || user);
  const info = {
    id: profile.id,
    full_name: dashboard?.advisorProfile?.fullName || profile.full_name,
    email: dashboard?.advisorProfile?.email || profile.email,
    diu_id: profile.diu_id,
    phone: dashboard?.advisorProfile?.phone || profile.phone,
    department_code: dashboard?.advisorProfile?.departmentCode || profile.department_code,
    designation: dashboard?.advisorProfile?.designation || "Faculty Academic Advisor",
    room_number: dashboard?.advisorProfile?.roomNumber || null,
    schedule: dashboard?.advisorProfile?.schedule || null,
    avatar_url: profile.avatar_url,
    activeSemesterLabel: dashboard?.activeSemester?.label || "Spring 2027",
  };

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={info.activeSemesterLabel}
    >
      <AdvisorProfileView profile={info} />
    </AppShell>
  );
}
