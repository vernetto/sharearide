import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useNavigate } from "react-router-dom";
import { ApiError } from "../../lib/apiClient";
import { useJoinByInviteCode } from "./api";

export function JoinCommunityForm({ onDone }: { onDone: () => void }) {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const [inviteCode, setInviteCode] = useState("");
  const [error, setError] = useState<string | null>(null);
  const joinByInviteCode = useJoinByInviteCode();

  function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    setError(null);
    joinByInviteCode.mutate(inviteCode.trim().toUpperCase(), {
      onSuccess: (community) => {
        onDone();
        navigate(`/communities/${community.id}`);
      },
      onError: (err) => {
        setError(err instanceof ApiError ? err.message : t("common.error"));
      },
    });
  }

  return (
    <form onSubmit={handleSubmit} className="flex items-start gap-2 rounded-lg border border-gray-200 bg-white p-4">
      <div className="flex-1">
        <input
          type="text"
          value={inviteCode}
          onChange={(event) => setInviteCode(event.target.value)}
          placeholder={t("community.join.codePlaceholder")}
          className="w-full rounded-md border border-gray-300 px-3 py-2 text-sm uppercase"
        />
        {error && <p className="mt-1 text-sm text-red-600">{error}</p>}
      </div>
      <button
        type="submit"
        disabled={joinByInviteCode.isPending || !inviteCode.trim()}
        className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700 disabled:opacity-50"
      >
        {joinByInviteCode.isPending ? t("community.join.joining") : t("community.join.submit")}
      </button>
    </form>
  );
}
