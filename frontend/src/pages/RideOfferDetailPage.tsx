import { useNavigate, useParams } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { useAuth } from "../auth/AuthContext";
import { useCancelRideOffer, useRideOffer } from "../features/rides/api";
import { BookingSection } from "../features/booking/BookingSection";

export function RideOfferDetailPage() {
  const { communityId, rideOfferId } = useParams();
  const { t, i18n } = useTranslation();
  const { user } = useAuth();
  const navigate = useNavigate();

  const { data: ride, isLoading } = useRideOffer(rideOfferId);
  const cancelRideOffer = useCancelRideOffer(rideOfferId ?? "", communityId);

  if (isLoading || !ride) {
    return <p className="text-sm text-gray-500">{t("common.loading")}</p>;
  }

  const isDriver = user?.id === ride.driver.id;
  const formattedDate = new Intl.DateTimeFormat(i18n.language, {
    weekday: "long",
    day: "numeric",
    month: "long",
    year: "numeric",
  }).format(new Date(`${ride.departureDate}T00:00:00`));

  function handleCancel() {
    if (window.confirm(t("ride.form.cancelConfirm"))) {
      cancelRideOffer.mutate(undefined, { onSuccess: () => navigate(`/communities/${communityId}`) });
    }
  }

  return (
    <div className="mx-auto max-w-2xl space-y-6">
      <div className="rounded-lg border border-gray-200 bg-white p-6">
        <div className="flex items-start justify-between">
          <div className="flex items-center gap-3 text-xl font-bold text-gray-900">
            <span>{ride.originCity.name}</span>
            <span className="text-gray-400">&rarr;</span>
            <span>{ride.destinationCity.name}</span>
          </div>
          {ride.status === "CANCELLED" && (
            <span className="rounded-full bg-red-100 px-2 py-0.5 text-xs font-medium text-red-700">
              {t("ride.status.CANCELLED")}
            </span>
          )}
        </div>
        <p className="mt-2 text-gray-600">
          {formattedDate} &middot; {ride.departureTime.slice(0, 5)}
        </p>
        <p className="mt-1 text-sm text-gray-500">
          {ride.seatsAvailable > 0
            ? t("ride.seatsAvailable", { count: ride.seatsAvailable })
            : t("ride.noSeatsLeft")}
          {" "}
          / {t("ride.seats")}: {ride.seatsTotal}
        </p>
        {ride.notes && <p className="mt-4 whitespace-pre-wrap text-sm text-gray-700">{ride.notes}</p>}
        <p className="mt-4 text-sm text-gray-500">{t("ride.postedBy", { name: ride.driver.displayName })}</p>

        {isDriver && ride.status === "ACTIVE" && (
          <button
            type="button"
            onClick={handleCancel}
            className="mt-4 text-sm font-medium text-red-600 hover:underline"
          >
            {t("ride.form.cancel")}
          </button>
        )}
      </div>

      <BookingSection ride={ride} isDriver={isDriver} />
    </div>
  );
}
