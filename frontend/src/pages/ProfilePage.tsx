import { useTranslation } from "react-i18next";
import { useAuth } from "../auth/AuthContext";
import { LanguageSwitcher } from "../components/LanguageSwitcher";

export function ProfilePage() {
  const { t } = useTranslation();
  const { user } = useAuth();

  if (!user) {
    return null;
  }

  return (
    <div className="mx-auto max-w-md">
      <h1 className="text-xl font-bold text-gray-900">{t("nav.profile")}</h1>
      <div className="mt-6 flex items-center gap-4 rounded-lg border border-gray-200 bg-white p-4">
        {user.avatarUrl ? (
          <img src={user.avatarUrl} alt="" className="h-14 w-14 rounded-full" />
        ) : (
          <div className="flex h-14 w-14 items-center justify-center rounded-full bg-brand-100 text-lg font-semibold text-brand-700">
            {user.displayName.charAt(0).toUpperCase()}
          </div>
        )}
        <div>
          <p className="font-semibold text-gray-900">{user.displayName}</p>
          <p className="text-sm text-gray-500">{user.email}</p>
        </div>
      </div>
      <div className="mt-6 flex items-center justify-between rounded-lg border border-gray-200 bg-white p-4">
        <span className="text-sm font-medium text-gray-700">{t("common.language")}</span>
        <LanguageSwitcher />
      </div>
    </div>
  );
}
