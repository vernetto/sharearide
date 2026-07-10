import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { useMyThreads } from "./api";

export function ThreadList() {
  const { t, i18n } = useTranslation();
  const { data, isLoading } = useMyThreads();

  if (isLoading) {
    return <p className="text-sm text-gray-500">{t("common.loading")}</p>;
  }

  const threads = data?.content ?? [];
  if (threads.length === 0) {
    return <p className="text-sm text-gray-500">{t("messaging.noConversationsYet")}</p>;
  }

  return (
    <ul className="divide-y divide-gray-100 rounded-lg border border-gray-200 bg-white">
      {threads.map((thread) => (
        <li key={thread.id}>
          <Link to={`/inbox/${thread.id}`} className="flex items-center justify-between px-4 py-3 hover:bg-gray-50">
            <div>
              <p className="font-medium text-gray-900">{thread.otherParticipantName}</p>
              {thread.lastMessageAt && (
                <p className="text-xs text-gray-400">
                  {new Intl.DateTimeFormat(i18n.language, { dateStyle: "medium", timeStyle: "short" }).format(
                    new Date(thread.lastMessageAt),
                  )}
                </p>
              )}
            </div>
            {thread.unreadCount > 0 && (
              <span className="rounded-full bg-brand-600 px-2 py-0.5 text-xs font-semibold text-white">
                {thread.unreadCount}
              </span>
            )}
          </Link>
        </li>
      ))}
    </ul>
  );
}
