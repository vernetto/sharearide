import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { notificationLink } from "./notificationLink";
import { useMarkNotificationRead } from "./api";
import type { NotificationResponse } from "./types";

export function NotificationItem({ notification, onNavigate }: { notification: NotificationResponse; onNavigate?: () => void }) {
  const { t, i18n } = useTranslation();
  const markRead = useMarkNotificationRead();

  return (
    <Link
      to={notificationLink(notification)}
      onClick={() => {
        if (!notification.read) {
          markRead.mutate(notification.id);
        }
        onNavigate?.();
      }}
      className={`block px-4 py-3 text-sm hover:bg-gray-50 ${notification.read ? "" : "bg-brand-50/60"}`}
    >
      <p className="text-gray-800">{t(`notification.${notification.type}`, notification.payload)}</p>
      <p className="mt-1 text-xs text-gray-400">
        {new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" }).format(
          new Date(notification.createdAt),
        )}
      </p>
    </Link>
  );
}
