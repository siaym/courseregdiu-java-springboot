import { apiRequest, clearStoredJwt, setStoredJwt } from "@/lib/api/client";
import type { BackendUserMe } from "@/lib/api/server-client";

export interface LoginResponseDto {
  accessToken: string;
  tokenType: string;
  expiresInMs: number;
  user: BackendUserMe;
}

export async function loginWithPassword(email: string, password: string): Promise<LoginResponseDto> {
  const res = await apiRequest<LoginResponseDto>("/api/auth/login", {
    method: "POST",
    token: null,
    body: JSON.stringify({ email, password }),
  });
  setStoredJwt(res.data.accessToken);
  return res.data;
}

export async function loginWithGoogleIdToken(idToken: string): Promise<LoginResponseDto> {
  const res = await apiRequest<LoginResponseDto>("/api/auth/google", {
    method: "POST",
    token: null,
    body: JSON.stringify({ idToken }),
  });
  setStoredJwt(res.data.accessToken);
  return res.data;
}

export async function logoutFromBackend(): Promise<void> {
  try {
    await apiRequest("/api/auth/logout", { method: "POST" });
  } catch {
    // Stateless logout; always clear client token
  } finally {
    clearStoredJwt();
  }
}

export async function fetchCurrentUser(): Promise<BackendUserMe> {
  const res = await apiRequest<BackendUserMe>("/api/auth/me");
  return res.data;
}
