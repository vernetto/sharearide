import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { useCommunity } from "../features/community/api";
import { useRideOffers } from "../features/rides/api";
import { RideOfferCard } from "../features/rides/RideOfferCard";
import { RideOfferFilterBar, type RideOfferFilterState } from "../features/rides/RideOfferFilterBar";

const EMPTY_FILTERS: RideOfferFilterState = { originCity: null, destinationCity: null, date: "", includePast: false };

export function CommunityDetailPage() {
  const { communityId } = useParams();
  const { t } = useTranslation();
  const [filters, setFilters] = useState<RideOfferFilterState>(EMPTY_FILTERS);

  const { data: community, isLoading: isLoadingCommunity } = useCommunity(communityId);
  const { data: rideOffers, isLoading: isLoadingRides } = useRideOffers(communityId, {
    originCityId: filters.originCity?.id,
    destinationCityId: filters.destinationCity?.id,
    date: filters.date || undefined,
    includePast: filters.includePast,
  });

  if (isLoadingCommunity || !community) {
    return <p className="text-sm text-gray-500">{t("common.loading")}</p>;
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <div>
          <h1 className="text-xl font-bold text-gray-900">{community.name}</h1>
          {community.description && <p className="mt-1 text-sm text-gray-500">{community.description}</p>}
          <p className="mt-1 text-xs text-gray-400">{t("community.members", { count: community.memberCount })}</p>
        </div>
        <Link
          to={`/communities/${communityId}/ride-offers/new`}
          className="inline-block rounded-md bg-brand-600 px-4 py-2 text-center text-sm font-medium text-white hover:bg-brand-700"
        >
          {t("community.postRide")}
        </Link>
      </div>

      {(community.myRole === "OWNER" || community.myRole === "ADMIN") && (
        <div className="rounded-lg border border-gray-200 bg-white p-4 text-sm">
          <span className="font-medium text-gray-700">{t("community.inviteCode")}:</span>{" "}
          <code className="rounded bg-gray-100 px-2 py-0.5">{community.inviteCode}</code>
          <p className="mt-1 text-xs text-gray-400">{t("community.inviteCodeHelp")}</p>
        </div>
      )}

      <div>
        <h2 className="text-lg font-bold text-gray-900">{t("community.rides")}</h2>
        <div className="mt-3">
          <RideOfferFilterBar value={filters} onChange={setFilters} />
        </div>
        <div className="mt-4 grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {isLoadingRides ? (
            <p className="text-sm text-gray-500">{t("common.loading")}</p>
          ) : rideOffers && rideOffers.content.length > 0 ? (
            rideOffers.content.map((ride) => <RideOfferCard key={ride.id} ride={ride} />)
          ) : (
            <p className="text-sm text-gray-500">{t("ride.noRidesFound")}</p>
          )}
        </div>
      </div>
    </div>
  );
}
