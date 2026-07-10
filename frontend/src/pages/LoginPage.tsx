import { Navigate } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { useAuth } from "../auth/AuthContext";
import { GoogleLoginButton } from "../auth/GoogleLoginButton";
import { LanguageSwitcher } from "../components/LanguageSwitcher";

export function LoginPage() {
  const { t } = useTranslation();
  const { isAuthenticated } = useAuth();

  if (isAuthenticated) {
    return <Navigate to="/communities" replace />;
  }

  return (
    <div className="flex min-h-screen flex-col items-center justify-center gap-8 px-4">
      <div className="absolute right-4 top-4">
        <LanguageSwitcher />
      </div>
      <div className="w-full max-w-sm rounded-xl border border-gray-200 bg-white p-8 text-center shadow-sm">
        <h1 className="text-2xl font-bold text-brand-700">{t("app.name")}</h1>
        <h2 className="mt-4 text-lg font-semibold text-gray-900">{t("auth.loginTitle")}</h2>
        <p className="mt-2 text-sm text-gray-500">{t("auth.loginSubtitle")}</p>
        <div className="mt-6 flex justify-center">
          <GoogleLoginButton />
        </div>
      </div>
    </div>
  );
}
