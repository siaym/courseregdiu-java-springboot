export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL?.replace(/\/$/, "") || "http://localhost:8080";

const TOKEN_STORAGE_KEY = "diu_jwt";

export interface ApiEnvelope<T> {
  success: boolean;
  message?: string | null;
  data: T;
  timestamp?: string;
}

export interface ApiErrorEnvelope {
  success: false;
  status: number;
  error: string;
  message: string;
  fieldErrors?: Record<string, string>;
}

export function getStoredJwt(): string | null {
  if (typeof window === "undefined") return null;
  const fromStorage = window.localStorage.getItem(TOKEN_STORAGE_KEY);
  if (fromStorage) return fromStorage;
  const match = document.cookie.match(/(?:^|;\s*)diu_jwt=([^;]+)/);
  return match ? decodeURIComponent(match[1]) : null;
}

export function setStoredJwt(token: string) {
  if (typeof window === "undefined") return;
  window.localStorage.setItem(TOKEN_STORAGE_KEY, token);
  document.cookie = `diu_jwt=${encodeURIComponent(token)}; Path=/; Max-Age=86400; SameSite=Lax`;
}

export function clearStoredJwt() {
  if (typeof window === "undefined") return;
  window.localStorage.removeItem(TOKEN_STORAGE_KEY);
  document.cookie = "diu_jwt=; Path=/; Max-Age=0; SameSite=Lax";
}

export class ApiRequestError extends Error {
  status: number;
  fieldErrors?: Record<string, string>;

  constructor(message: string, status: number, fieldErrors?: Record<string, string>) {
    super(message);
    this.name = "ApiRequestError";
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit & { token?: string | null } = {}
): Promise<ApiEnvelope<T>> {
  const token = options.token !== undefined ? options.token : getStoredJwt();
  const headers = new Headers(options.headers || {});
  if (!headers.has("Content-Type") && options.body) {
    headers.set("Content-Type", "application/json");
  }
  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers,
    credentials: "include",
    cache: "no-store",
  });

  const payload = await response.json().catch(() => null);

  if (!response.ok) {
    if (response.status === 401 && typeof window !== "undefined") {
      clearStoredJwt();
    }
    const errPayload = payload as ApiErrorEnvelope | null;
    throw new ApiRequestError(
      errPayload?.message || `Request failed with status ${response.status}`,
      response.status,
      errPayload?.fieldErrors
    );
  }

  return payload as ApiEnvelope<T>;
}
