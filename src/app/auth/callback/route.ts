import { NextResponse } from "next/server";

export function validateSafeRedirect(target: string | null | undefined): string {
  if (!target) return "/dashboard";
  const trimmed = target.trim();
  if (
    !trimmed.startsWith("/") ||
    trimmed.startsWith("//") ||
    trimmed.startsWith("/\\") ||
    trimmed.includes("://") ||
    trimmed.includes("\r") ||
    trimmed.includes("\n")
  ) {
    return "/dashboard";
  }
  const allowedPrefixes = [
    "/dashboard",
    "/courses",
    "/student",
    "/schedule",
    "/advisor",
    "/admin",
    "/onboarding",
  ];
  const isWhitelisted = allowedPrefixes.some(
    (prefix) => trimmed === prefix || trimmed.startsWith(`${prefix}/`) || trimmed.startsWith(`${prefix}?`)
  );
  return isWhitelisted ? trimmed : "/dashboard";
}

export async function GET(request: Request) {
  const requestUrl = new URL(request.url);
  const loginUrl = new URL("/login", requestUrl.origin);
  return NextResponse.redirect(loginUrl);
}
