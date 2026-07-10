import { useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { useAuth } from "../../auth/AuthContext";
import { useMarkThreadRead, useSendMessage, useThread, useThreadMessages } from "./api";

export function ThreadView({ threadId }: { threadId: string }) {
  const { t, i18n } = useTranslation();
  const { user } = useAuth();
  const [draft, setDraft] = useState("");
  const bottomRef = useRef<HTMLDivElement>(null);

  const { data: thread } = useThread(threadId);
  const { data: messagesPage } = useThreadMessages(threadId);
  const sendMessage = useSendMessage(threadId);
  const markRead = useMarkThreadRead(threadId);

  const messages = messagesPage?.content ?? [];

  useEffect(() => {
    markRead.mutate();
    // Only mark read once per thread visit, not on every poll refresh.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [threadId]);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages.length]);

  function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    if (!draft.trim()) {
      return;
    }
    sendMessage.mutate(draft.trim(), { onSuccess: () => setDraft("") });
  }

  return (
    <div className="flex h-[calc(100vh-160px)] flex-col rounded-lg border border-gray-200 bg-white">
      <div className="flex items-center gap-2 border-b border-gray-100 px-4 py-3">
        <Link to="/inbox" className="text-sm text-gray-400 hover:text-gray-600">
          &larr;
        </Link>
        <h1 className="font-semibold text-gray-900">{thread?.otherParticipantName}</h1>
      </div>
      <div className="flex-1 space-y-3 overflow-y-auto px-4 py-4">
        {messages.map((message) =>
          message.system ? (
            <p key={message.id} className="text-center text-xs text-gray-400">
              {message.body}
            </p>
          ) : (
            <div
              key={message.id}
              className={`flex ${message.senderId === user?.id ? "justify-end" : "justify-start"}`}
            >
              <div
                className={`max-w-xs rounded-lg px-3 py-2 text-sm ${
                  message.senderId === user?.id ? "bg-brand-600 text-white" : "bg-gray-100 text-gray-900"
                }`}
              >
                <p>{message.body}</p>
                <p className={`mt-1 text-[10px] ${message.senderId === user?.id ? "text-brand-100" : "text-gray-400"}`}>
                  {new Intl.DateTimeFormat(i18n.language, { timeStyle: "short" }).format(new Date(message.createdAt))}
                </p>
              </div>
            </div>
          ),
        )}
        <div ref={bottomRef} />
      </div>
      <form onSubmit={handleSubmit} className="flex gap-2 border-t border-gray-100 p-3">
        <input
          type="text"
          value={draft}
          onChange={(event) => setDraft(event.target.value)}
          placeholder={t("messaging.typeMessage")}
          className="flex-1 rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
        <button
          type="submit"
          disabled={sendMessage.isPending || !draft.trim()}
          className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700 disabled:opacity-50"
        >
          {t("messaging.send")}
        </button>
      </form>
    </div>
  );
}
