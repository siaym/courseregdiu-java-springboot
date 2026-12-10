import { LoginPageView, type LoginPageProps } from "@/components/auth/login-view";

export { LoginPageView as PreservedLoginPage } from "@/components/auth/login-view";

/**
 * Universal Login Page backed by Spring Boot Email/Password + JWT Authentication.
 */
export default async function LoginPage({ searchParams }: LoginPageProps = {}) {
  const params = searchParams ? await searchParams : {};
  return <LoginPageView searchParams={params} emailAuthEnabled={true} />;
}
