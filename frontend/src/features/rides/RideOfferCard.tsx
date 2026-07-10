import { Link, useParams } from "react-router-dom";
import { useTranslation } from "react-i18next";
import type { RideOfferResponse } from "./types";

export function RideOfferCard({ ride }: { ride: RideOfferResponse }) {
  const { t, i18n } = useTranslation();
  const { communityId } = useParams();

  const formattedDate = new Intl.DateTimeFormat(i18n.language, {
    weekday: "short",
    day: "numeric",
    month: "short",
    year: "numeric",
  }).format(new Date(`${ride.departureDate}T00:00:00`));

  return (
    <Link
      to={`/communities/${communityId}/ride-offers/${ride.id}`}
      className="block rounded-lg border border-gray-200 bg-white p-4 shadow-sm transition hover:border-brand-300 hover:shadow-md"
    >
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2 font-semibold text-gray-900">
          <span>{ride.originCity.name}</span>
          <span className="text-gray-400">&rarr;</span>
          <span>{ride.destinationCity.name}</span>
        </div>
        {ride.seatsAvailable === 0 ? (
          <span className="rounded-full bg-gray-100 px-2 py-0.5 text-xs font-medium text-gray-500">
            {t("ride.noSeatsLeft")}
          </span>
        ) : (
          <span className="rounded-full bg-brand-50 px-2 py-0.5 text-xs font-medium text-brand-700">
            {t("ride.seatsAvailable", { count: ride.seatsAvailable })}
          </span>
        )}
      </div>
      <p className="mt-1 text-sm text-gray-500">
        {formattedDate} &middot; {ride.departureTime.slice(0, 5)}
      </p>
      <p className="mt-2 text-xs text-gray-400">{t("ride.postedBy", { name: ride.driver.displayName })}</p>
    </Link>
  );
}
