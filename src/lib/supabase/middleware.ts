import { NextResponse, type NextRequest } from "next/server";

const PUBLIC_PATHS = new Set(["/", "/login", "/privacy", "/terms", "/unauthorized"]);

/**
 * Next.js edge middleware enforcing Spring Boot JWT cookie presence on protected routes.
 * Role-based authorization and token signature verification are enforced on the Spring Boot backend
 * and in Server Component auth guards.
 */
export async function updateSession(request: NextRequest) {
  const pathname = request.nextUrl.pathname;

  if (PUBLIC_PATHS.has(pathname) || pathname.startsWith("/api/")) {
    return NextResponse.next({
      request: { headers: request.headers },
    });
  }

  const jwt = request.cookies.get("diu_jwt")?.value;
  if (!jwt) {
    const redirectUrl = request.nextUrl.clone();
    redirectUrl.pathname = "/login";
    redirectUrl.searchParams.set("returnTo", pathname);
    return NextResponse.redirect(redirectUrl);
  }

  return NextResponse.next({
    request: { headers: request.headers },
  });
}
