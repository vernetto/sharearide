import { useTranslation } from "react-i18next";
import { SUPPORTED_LANGUAGES, type SupportedLanguage } from "../i18n";
import { useAuth } from "../auth/AuthContext";
import { api } from "../lib/apiClient";

const LANGUAGE_LABELS: Record<SupportedLanguage, string> = {
  en: "English",
  de: "Deutsch",
  it: "Italiano",
  fr: "Français",
  es: "Español",
  pt: "Português",
};

export function LanguageSwitcher() {
  const { i18n, t } = useTranslation();
  const { isAuthenticated, updateUser, user } = useAuth();

  async function handleChange(event: React.ChangeEvent<HTMLSelectElement>) {
    const next = event.target.value as SupportedLanguage;
    await i18n.changeLanguage(next);
    if (isAuthenticated && user) {
      try {
        const updated = await api.patch<typeof user>("/api/users/me", { preferredLocale: next.toUpperCase() });
        updateUser(updated);
      } catch {
        // Best-effort sync; the UI language has already switched regardless.
      }
    }
  }

  return (
    <select
      aria-label={t("common.language")}
      value={i18n.language}
      onChange={handleChange}
      className="rounded-md border border-gray-300 bg-white px-2 py-1 text-sm text-gray-700"
    >
      {SUPPORTED_LANGUAGES.map((lang) => (
        <option key={lang} value={lang}>
          {LANGUAGE_LABELS[lang]}
        </option>
      ))}
    </select>
  );
}
