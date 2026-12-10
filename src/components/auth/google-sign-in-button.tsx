"use client";

import * as React from "react";
import { useRouter } from "next/navigation";
import { AlertCircle } from "lucide-react";
import { loginWithGoogleIdToken } from "@/lib/api/auth";

declare global {
  interface Window {
    google?: {
      accounts?: {
        id?: {
          initialize: (config: {
            client_id: string;
            callback: (response: { credential?: string }) => void;
            hd?: string;
          }) => void;
          renderButton: (
            parent: HTMLElement,
            options: Record<string, unknown>
          ) => void;
        };
      };
    };
  }
}

export function GoogleSignInButton({ redirectTo = "/dashboard" }: { redirectTo?: string }) {
  const router = useRouter();
  const buttonRef = React.useRef<HTMLDivElement | null>(null);
  const [error, setError] = React.useState<string | null>(null);
  const [loading, setLoading] = React.useState(false);

  const clientId = process.env.NEXT_PUBLIC_GOOGLE_CLIENT_ID?.trim() || "";

  React.useEffect(() => {
    if (!clientId || !buttonRef.current) return;

    const initGoogle = () => {
      if (!window.google?.accounts?.id || !buttonRef.current) return;
      window.google.accounts.id.initialize({
        client_id: clientId,
        callback: async (response) => {
          if (!response.credential) {
            setError("Google did not return a valid credential.");
            return;
          }
          setError(null);
          setLoading(true);
          try {
            const loginRes = await loginWithGoogleIdToken(response.credential);
            const role = loginRes.user.role;
            if (role === "admin") {
              router.replace("/admin");
            } else if (role === "advisor") {
              router.replace("/advisor");
            } else if (!loginRes.user.onboardingCompleted) {
              router.replace("/onboarding");
            } else {
              router.replace(redirectTo || "/dashboard");
            }
            router.refresh();
          } catch (err) {
            setError(err instanceof Error ? err.message : "Google authentication failed.");
          } finally {
            setLoading(false);
          }
        },
      });
      buttonRef.current.innerHTML = "";
      window.google.accounts.id.renderButton(buttonRef.current, {
        theme: "filled_black",
        size: "large",
        width: "360",
        text: "continue_with",
      });
    };

    if (window.google?.accounts?.id) {
      initGoogle();
      return;
    }

    const script = document.createElement("script");
    script.src = "https://accounts.google.com/gsi/client";
    script.async = true;
    script.defer = true;
    script.onload = initGoogle;
    document.head.appendChild(script);
  }, [clientId, redirectTo, router]);

  if (!clientId) {
    return (
      <div className="rounded-lg border border-[#1c263c] bg-[#0b0f19]/60 px-3 py-2 text-[11px] text-[#8e9db2] text-center">
        Google Sign-In is available when <code className="text-slate-300">NEXT_PUBLIC_GOOGLE_CLIENT_ID</code> is configured.
      </div>
    );
  }

  return (
    <div className="space-y-2">
      <div ref={buttonRef} className={`flex justify-center ${loading ? "opacity-60 pointer-events-none" : ""}`} />
      {error && (
        <div className="flex items-start gap-2 rounded-lg border border-rose-800/70 bg-rose-950/40 px-3 py-2 text-xs text-rose-200">
          <AlertCircle className="h-3.5 w-3.5 mt-0.5 shrink-0 text-rose-400" />
          <span>{error}</span>
        </div>
      )}
    </div>
  );
}
