import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { API_BASE_URL, type ApiEnvelope } from "@/lib/api/client";

export interface BackendUserMe {
  id: string;
  diuId: string | null;
  fullName: string;
  email: string;
  role: "student" | "advisor" | "department_head" | "admin";
  departmentCode: string | null;
  batch: string | null;
  cgpa: number | null;
  completedCredits: number | null;
  phone: string | null;
  avatarUrl: string | null;
  onboardingCompleted: boolean;
}

export async function getServerJwt(): Promise<string | null> {
  try {
    const cookieStore = await cookies();
    return cookieStore.get("diu_jwt")?.value || null;
  } catch {
    return null;
  }
}

export async function serverApiGet<T>(path: string, token?: string | null): Promise<T | null> {
  const jwt = token !== undefined ? token : await getServerJwt();
  if (!jwt) return null;

  try {
    const res = await fetch(`${API_BASE_URL}${path}`, {
      method: "GET",
      headers: {
        Authorization: `Bearer ${jwt}`,
        Accept: "application/json",
      },
      cache: "no-store",
    });
    if (!res.ok) return null;
    const json = (await res.json()) as ApiEnvelope<T>;
    return json.data;
  } catch {
    return null;
  }
}

export async function requireBackendAuth(returnTo = "/dashboard"): Promise<{
  token: string;
  user: BackendUserMe;
}> {
  const token = await getServerJwt();
  if (!token) {
    redirect(`/login?returnTo=${encodeURIComponent(returnTo)}`);
  }
  const user = await serverApiGet<BackendUserMe>("/api/auth/me", token);
  if (!user) {
    redirect(`/login?returnTo=${encodeURIComponent(returnTo)}`);
  }
  return { token, user };
}

export async function requireBackendStudent(returnTo = "/dashboard") {
  const session = await requireBackendAuth(returnTo);
  if (session.user.role !== "student") {
    redirect(session.user.role === "advisor" ? "/advisor" : "/unauthorized");
  }
  return session;
}

export async function requireBackendAdvisor(returnTo = "/advisor") {
  const session = await requireBackendAuth(returnTo);
  if (session.user.role !== "advisor") {
    redirect(session.user.role === "student" ? "/dashboard" : "/unauthorized");
  }
  return session;
}

export async function requireBackendAdmin(returnTo = "/admin") {
  const session = await requireBackendAuth(returnTo);
  if (session.user.role !== "admin") {
    redirect(session.user.role === "advisor" ? "/advisor" : "/dashboard");
  }
  return session;
}

export async function serverApiMutate<T>(
  path: string,
  method: "POST" | "PATCH" | "DELETE",
  body?: unknown
): Promise<{ success: boolean; data?: T; message?: string; error?: string }> {
  const jwt = await getServerJwt();
  if (!jwt) {
    return { success: false, error: "Authentication required." };
  }
  try {
    const res = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers: {
        Authorization: `Bearer ${jwt}`,
        "Content-Type": "application/json",
        Accept: "application/json",
      },
      body: body !== undefined ? JSON.stringify(body) : undefined,
      cache: "no-store",
    });
    const json = await res.json().catch(() => null);
    if (!res.ok) {
      return {
        success: false,
        error: json?.message || `Request failed with status ${res.status}`,
      };
    }
    return {
      success: true,
      data: json?.data as T,
      message: json?.message || undefined,
    };
  } catch (err) {
    return {
      success: false,
      error: err instanceof Error ? err.message : "Backend communication error.",
    };
  }
}
