import Link from "next/link";
import { AppShell } from "@/components/shell/app-shell";
import { AdvisorReviewView } from "@/components/advisor/advisor-review-view";
import { AlertCircle, ArrowLeft } from "lucide-react";
import { requireBackendAdvisor, serverApiGet } from "@/lib/api/server-client";
import { toAdvisorReviewDetail, toAppShellUser, toProfileRow } from "@/lib/api/mappers";
import type { BackendRegistrationApplication } from "@/lib/api/student";

interface AdvisorReviewPageProps {
  params: Promise<{ id: string }>;
}

export default async function AdvisorReviewPage({ params }: AdvisorReviewPageProps) {
  const { id } = await params;
  const { token, user } = await requireBackendAdvisor(`/advisor/review/${id}`);
  const app = await serverApiGet<BackendRegistrationApplication>(`/api/advisor/applications/${id}`, token);

  const profile = toProfileRow(user);
  const detail = app ? toAdvisorReviewDetail(app) : null;

  return (
    <AppShell
      user={toAppShellUser(profile)}
      profile={profile}
      activeSemesterLabel={detail?.semester.label || "Spring 2027"}
    >
      {detail ? (
        <AdvisorReviewView key={detail.registration.id} detail={detail} />
      ) : (
        <div className="max-w-2xl mx-auto py-12 text-center space-y-4">
          <div className="mx-auto w-14 h-14 rounded-2xl bg-rose-950/50 border border-rose-800/60 flex items-center justify-center">
            <AlertCircle className="h-7 w-7 text-rose-400" />
          </div>
          <h1 className="text-xl font-bold text-white">Application Not Found</h1>
          <p className="text-xs text-[#8e9db2]">
            The requested registration application could not be loaded or is not assigned to you.
          </p>
          <Link
            href="/advisor/queue"
            className="inline-flex items-center gap-2 px-4 py-2 rounded-xl bg-[#172136] hover:bg-[#1e293b] border border-[#263552] text-xs font-medium text-white transition-colors"
          >
            <ArrowLeft className="h-4 w-4" />
            <span>Back to Application Center</span>
          </Link>
        </div>
      )}
    </AppShell>
  );
}
