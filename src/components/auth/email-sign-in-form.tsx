"use client";

import * as React from "react";
import { useRouter } from "next/navigation";
import { Mail, Lock, ArrowRight, Loader2, AlertCircle } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { loginWithPassword } from "@/lib/api/auth";

interface EmailSignInFormProps {
  redirectTo?: string;
}

export function EmailSignInForm({ redirectTo }: EmailSignInFormProps) {
  const router = useRouter();
  const [email, setEmail] = React.useState("");
  const [password, setPassword] = React.useState("");
  const [isLoading, setIsLoading] = React.useState(false);
  const [errorMessage, setErrorMessage] = React.useState<string | null>(null);

  const handlePasswordSignIn = async (e: React.FormEvent) => {
    e.preventDefault();
    setErrorMessage(null);

    if (!email.trim() || !password) {
      setErrorMessage("Please enter both your institutional email and password.");
      return;
    }

    setIsLoading(true);
    try {
      const res = await loginWithPassword(email.trim(), password);
      const role = res.user.role;
      const target =
        role === "admin"
          ? "/admin"
          : role === "advisor"
            ? "/advisor"
            : !res.user.onboardingCompleted
              ? "/onboarding"
              : redirectTo && redirectTo.startsWith("/") && !redirectTo.startsWith("/advisor") && !redirectTo.startsWith("/admin")
                ? redirectTo
                : "/dashboard";
      router.push(target);
      router.refresh();
    } catch (err) {
      setErrorMessage(err instanceof Error ? err.message : "Invalid email or password.");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="space-y-4">
      {errorMessage && (
        <Alert variant="destructive" className="border-rose-800/80 bg-rose-950/40 text-rose-200 py-2.5">
          <AlertCircle className="h-4 w-4 shrink-0" />
          <AlertDescription className="text-xs leading-relaxed">{errorMessage}</AlertDescription>
        </Alert>
      )}

      <form onSubmit={handlePasswordSignIn} className="space-y-3.5">
        <div className="space-y-1.5">
          <Label htmlFor="login-email" className="text-xs font-medium text-slate-300">
            Institutional Email
          </Label>
          <div className="relative">
            <Mail className="absolute left-3 top-2.5 h-4 w-4 text-slate-500" />
            <Input
              id="login-email"
              type="email"
              placeholder="name@diu.edu.bd"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              disabled={isLoading}
              required
              className="pl-9 bg-[#0b0f19] border-[#1c263c] text-white placeholder:text-slate-600 focus-visible:ring-[#155dc0]"
            />
          </div>
        </div>

        <div className="space-y-1.5">
          <Label htmlFor="login-password" className="text-xs font-medium text-slate-300">
            Password
          </Label>
          <div className="relative">
            <Lock className="absolute left-3 top-2.5 h-4 w-4 text-slate-500" />
            <Input
              id="login-password"
              type="password"
              placeholder="Enter your password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              disabled={isLoading}
              required
              className="pl-9 bg-[#0b0f19] border-[#1c263c] text-white placeholder:text-slate-600 focus-visible:ring-[#155dc0]"
            />
          </div>
        </div>

        <Button
          type="submit"
          disabled={isLoading}
          className="w-full bg-[#155dc0] hover:bg-[#155dc0]/90 text-white font-semibold h-10"
        >
          {isLoading ? (
            <>
              <Loader2 className="mr-2 h-4 w-4 animate-spin" />
              Signing In...
            </>
          ) : (
            <>
              Sign In
              <ArrowRight className="ml-2 h-4 w-4" />
            </>
          )}
        </Button>
      </form>
    </div>
  );
}
