import { useTranslation } from "react-i18next";
import { AlertForm } from "../features/alerts/AlertForm";
import { AlertList } from "../features/alerts/AlertList";

export function AlertsPage() {
  const { t } = useTranslation();
  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-xl font-bold text-gray-900">{t("alert.title")}</h1>
        <p className="mt-1 text-sm text-gray-500">{t("alert.subtitle")}</p>
      </div>
      <AlertForm />
      <AlertList />
    </div>
  );
}
