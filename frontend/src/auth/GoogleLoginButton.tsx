import { useEffect, useRef, useState } from "react";
import { useTranslation } from "react-i18next";
import { useAuth } from "./AuthContext";

export function GoogleLoginButton() {
  const { loginWithGoogleIdToken } = useAuth();
  const { t } = useTranslation();
  const containerRef = useRef<HTMLDivElement>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID;
    if (!clientId || !containerRef.current || !window.google) {
      return;
    }

    window.google.accounts.id.initialize({
      client_id: clientId,
      callback: (response) => {
        loginWithGoogleIdToken(response.credential).catch(() => {
          setError(t("auth.loginError"));
        });
      },
    });
    window.google.accounts.id.renderButton(containerRef.current, {
      theme: "outline",
      size: "large",
      text: "signin_with",
      width: 280,
    });
  }, [loginWithGoogleIdToken, t]);

  return (
    <div>
      <div ref={containerRef} />
      {error && <p className="mt-3 text-sm text-red-600">{error}</p>}
    </div>
  );
}
