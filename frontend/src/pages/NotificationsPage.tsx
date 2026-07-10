import { useTranslation } from "react-i18next";
import { useMarkAllNotificationsRead, useNotifications } from "../features/notifications/api";
import { NotificationItem } from "../features/notifications/NotificationItem";

export function NotificationsPage() {
  const { t } = useTranslation();
  const { data: notifications, isLoading } = useNotifications(false);
  const markAllRead = useMarkAllNotificationsRead();

  return (
    <div className="mx-auto max-w-lg">
      <div className="mb-4 flex items-center justify-between">
        <h1 className="text-xl font-bold text-gray-900">{t("nav.notifications")}</h1>
        <button type="button" onClick={() => markAllRead.mutate()} className="text-sm text-brand-600 hover:underline">
          {t("notification.markAllRead")}
        </button>
      </div>
      {isLoading ? (
        <p className="text-sm text-gray-500">{t("common.loading")}</p>
      ) : (notifications?.content.length ?? 0) === 0 ? (
        <p className="text-sm text-gray-500">{t("notification.empty")}</p>
      ) : (
        <div className="divide-y divide-gray-100 rounded-lg border border-gray-200 bg-white">
          {notifications?.content.map((notification) => (
            <NotificationItem key={notification.id} notification={notification} />
          ))}
        </div>
      )}
    </div>
  );
}
