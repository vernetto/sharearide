import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import type { CommunityResponse } from "./types";

export function CommunityCard({ community }: { community: CommunityResponse }) {
  const { t } = useTranslation();

  return (
    <Link
      to={`/communities/${community.id}`}
      className="block rounded-lg border border-gray-200 bg-white p-4 shadow-sm transition hover:border-brand-300 hover:shadow-md"
    >
      <div className="flex items-start justify-between">
        <h3 className="font-semibold text-gray-900">{community.name}</h3>
        <span
          className={`rounded-full px-2 py-0.5 text-xs font-medium ${
            community.visibility === "PUBLIC" ? "bg-green-100 text-green-700" : "bg-gray-100 text-gray-600"
          }`}
        >
          {t(`community.${community.visibility === "PUBLIC" ? "public" : "private"}`)}
        </span>
      </div>
      {community.description && <p className="mt-1 line-clamp-2 text-sm text-gray-500">{community.description}</p>}
      <p className="mt-3 text-xs text-gray-400">
        {t("community.members", { count: community.memberCount })}
        {community.myRole && ` · ${t(`community.role.${community.myRole}`)}`}
      </p>
    </Link>
  );
}
