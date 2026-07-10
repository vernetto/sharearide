import { useTranslation } from "react-i18next";
import { useMyCommunities } from "../community/api";
import { useDeleteAlert, useMyAlerts, useToggleAlertActive } from "./api";

export function AlertList() {
  const { t, i18n } = useTranslation();
  const { data: alerts = [], isLoading } = useMyAlerts();
  const { data: communities = [] } = useMyCommunities();
  const toggleActive = useToggleAlertActive();
  const deleteAlert = useDeleteAlert();

  const communityNameById = new Map(communities.map((community) => [community.id, community.name]));

  if (isLoading) {
    return <p className="text-sm text-gray-500">{t("common.loading")}</p>;
  }
  if (alerts.length === 0) {
    return <p className="text-sm text-gray-500">{t("alert.noAlertsYet")}</p>;
  }

  return (
    <ul className="divide-y divide-gray-100 rounded-lg border border-gray-200 bg-white">
      {alerts.map((alert) => (
        <li key={alert.id} className="flex items-center justify-between px-4 py-3">
          <div>
            <p className="text-sm font-medium text-gray-900">
              {alert.originCity?.name ?? t("alert.anyCity")} &rarr; {alert.destinationCity?.name ?? t("alert.anyCity")}
            </p>
            <p className="text-xs text-gray-500">
              {communityNameById.get(alert.communityId)} &middot;{" "}
              {alert.rideDate
                ? new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium" }).format(new Date(`${alert.rideDate}T00:00:00`))
                : t("alert.anyDate")}
            </p>
          </div>
          <div className="flex items-center gap-2">
            <span
              className={`rounded-full px-2 py-0.5 text-xs font-medium ${
                alert.active ? "bg-green-100 text-green-700" : "bg-gray-100 text-gray-500"
              }`}
            >
              {t(alert.active ? "alert.active" : "alert.paused")}
            </span>
            <button
              type="button"
              onClick={() => toggleActive.mutate({ id: alert.id, active: !alert.active })}
              className="text-xs text-brand-600 hover:underline"
            >
              {t(alert.active ? "alert.pause" : "alert.resume")}
            </button>
            <button
              type="button"
              onClick={() => deleteAlert.mutate(alert.id)}
              className="text-xs text-red-600 hover:underline"
            >
              {t("alert.delete")}
            </button>
          </div>
        </li>
      ))}
    </ul>
  );
}
