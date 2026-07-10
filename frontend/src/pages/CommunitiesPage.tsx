import { useState } from "react";
import { useTranslation } from "react-i18next";
import { useMyCommunities, usePublicCommunities, useJoinPublicCommunity } from "../features/community/api";
import { CommunityCard } from "../features/community/CommunityCard";
import { CreateCommunityForm } from "../features/community/CreateCommunityForm";
import { JoinCommunityForm } from "../features/community/JoinCommunityForm";

export function CommunitiesPage() {
  const { t } = useTranslation();
  const [showCreateForm, setShowCreateForm] = useState(false);
  const [showJoinForm, setShowJoinForm] = useState(false);
  const [publicQuery, setPublicQuery] = useState("");

  const { data: myCommunities = [], isLoading: isLoadingMine } = useMyCommunities();
  const { data: publicResults } = usePublicCommunities(publicQuery);
  const joinPublicCommunity = useJoinPublicCommunity();

  return (
    <div className="space-y-10">
      <section>
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <h1 className="text-xl font-bold text-gray-900">{t("community.myCommunities")}</h1>
          <div className="flex flex-wrap gap-2">
            <button
              type="button"
              onClick={() => setShowJoinForm((v) => !v)}
              className="rounded-md border border-gray-300 px-3 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              {t("community.joinWithCode")}
            </button>
            <button
              type="button"
              onClick={() => setShowCreateForm((v) => !v)}
              className="rounded-md bg-brand-600 px-3 py-2 text-sm font-medium text-white hover:bg-brand-700"
            >
              {t("community.createCommunity")}
            </button>
          </div>
        </div>

        {showJoinForm && (
          <div className="mt-4">
            <JoinCommunityForm onDone={() => setShowJoinForm(false)} />
          </div>
        )}
        {showCreateForm && (
          <div className="mt-4">
            <CreateCommunityForm onDone={() => setShowCreateForm(false)} />
          </div>
        )}

        <div className="mt-6">
          {isLoadingMine ? (
            <p className="text-sm text-gray-500">{t("common.loading")}</p>
          ) : myCommunities.length === 0 ? (
            <p className="text-sm text-gray-500">{t("community.noCommunitiesYet")}</p>
          ) : (
            <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
              {myCommunities.map((community) => (
                <CommunityCard key={community.id} community={community} />
              ))}
            </div>
          )}
        </div>
      </section>

      <section>
        <h2 className="text-lg font-bold text-gray-900">{t("community.browsePublic")}</h2>
        <input
          type="text"
          value={publicQuery}
          onChange={(event) => setPublicQuery(event.target.value)}
          placeholder={t("community.searchPlaceholder")}
          className="mt-3 w-full max-w-sm rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
        <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {publicResults?.content.map((community) => (
            <div key={community.id} className="relative">
              <CommunityCard community={community} />
              {!community.myRole && (
                <button
                  type="button"
                  onClick={() => joinPublicCommunity.mutate(community.id)}
                  className="absolute right-3 top-3 rounded-md bg-white/90 px-2 py-1 text-xs font-medium text-brand-700 shadow hover:bg-white"
                >
                  {t("community.join.joinPublic")}
                </button>
              )}
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
