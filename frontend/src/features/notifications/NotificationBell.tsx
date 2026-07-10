import { useEffect, useRef, useState } from "react";
import { useTranslation } from "react-i18next";
import { useMarkAllNotificationsRead, useNotifications, useUnreadNotificationCount } from "./api";
import { NotificationItem } from "./NotificationItem";

export function NotificationBell() {
  const { t } = useTranslation();
  const [isOpen, setIsOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);

  const { data: unread } = useUnreadNotificationCount();
  const { data: notifications } = useNotifications(false);
  const markAllRead = useMarkAllNotificationsRead();

  useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (containerRef.current && !containerRef.current.contains(event.target as Node)) {
        setIsOpen(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const count = unread?.count ?? 0;

  return (
    <div ref={containerRef} className="relative">
      <button
        type="button"
        aria-label={t("nav.notifications")}
        onClick={() => setIsOpen((open) => !open)}
        className="relative rounded-full p-2 text-gray-500 hover:bg-gray-100 hover:text-gray-900"
      >
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="currentColor" className="h-5 w-5">
          <path d="M12 22a2.25 2.25 0 0 0 2.236-2h-4.472A2.25 2.25 0 0 0 12 22ZM18 16v-5a6 6 0 1 0-12 0v5l-1.72 1.72a.75.75 0 0 0 .53 1.28h14.38a.75.75 0 0 0 .53-1.28L18 16Z" />
        </svg>
        {count > 0 && (
          <span className="absolute -right-0.5 -top-0.5 flex h-4 min-w-4 items-center justify-center rounded-full bg-red-500 px-1 text-[10px] font-semibold text-white">
            {count > 9 ? "9+" : count}
          </span>
        )}
      </button>
      {isOpen && (
        <div className="absolute right-0 z-20 mt-2 w-80 max-w-[calc(100vw-2rem)] rounded-lg border border-gray-200 bg-white shadow-lg">
          <div className="flex items-center justify-between border-b border-gray-100 px-4 py-2">
            <span className="text-sm font-semibold text-gray-900">{t("nav.notifications")}</span>
            {count > 0 && (
              <button
                type="button"
                onClick={() => markAllRead.mutate()}
                className="text-xs text-brand-600 hover:underline"
              >
                {t("notification.markAllRead")}
              </button>
            )}
          </div>
          <div className="max-h-96 divide-y divide-gray-100 overflow-y-auto">
            {(notifications?.content.length ?? 0) === 0 ? (
              <p className="px-4 py-6 text-center text-sm text-gray-400">{t("notification.empty")}</p>
            ) : (
              notifications?.content.map((notification) => (
                <NotificationItem key={notification.id} notification={notification} onNavigate={() => setIsOpen(false)} />
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
}
