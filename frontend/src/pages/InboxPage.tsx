import { useTranslation } from "react-i18next";
import { ThreadList } from "../features/messaging/ThreadList";

export function InboxPage() {
  const { t } = useTranslation();
  return (
    <div>
      <h1 className="mb-4 text-xl font-bold text-gray-900">{t("nav.inbox")}</h1>
      <ThreadList />
    </div>
  );
}
