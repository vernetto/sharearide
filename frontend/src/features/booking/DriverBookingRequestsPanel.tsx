import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { useAcceptBookingRequest, useBookingRequestsForRide, useDeclineBookingRequest } from "./api";

const STATUS_COLORS: Record<string, string> = {
  PENDING: "bg-yellow-100 text-yellow-700",
  ACCEPTED: "bg-green-100 text-green-700",
  DECLINED: "bg-red-100 text-red-700",
  CANCELLED: "bg-gray-100 text-gray-500",
};

export function DriverBookingRequestsPanel({ rideOfferId }: { rideOfferId: string }) {
  const { t } = useTranslation();
  const { data: requests = [] } = useBookingRequestsForRide(rideOfferId, true);
  const acceptRequest = useAcceptBookingRequest(rideOfferId);
  const declineRequest = useDeclineBookingRequest(rideOfferId);

  return (
    <div className="rounded-lg border border-gray-200 bg-white p-4">
      <h2 className="font-semibold text-gray-900">{t("booking.requestsFromRiders")}</h2>
      {requests.length === 0 ? (
        <p className="mt-2 text-sm text-gray-500">{t("booking.noRequestsYet")}</p>
      ) : (
        <ul className="mt-3 space-y-3">
          {requests.map((request) => (
            <li key={request.id} className="flex items-center justify-between rounded-md border border-gray-100 p-3">
              <div>
                <p className="text-sm font-medium text-gray-900">{request.requesterName}</p>
                <p className="text-xs text-gray-500">{t("booking.seatsRequestedLabel", { count: request.seatsRequested })}</p>
                <Link to={`/inbox/${request.threadId}`} className="text-xs text-brand-600 hover:underline">
                  {t("booking.viewConversation")}
                </Link>
              </div>
              <div className="flex items-center gap-2">
                {request.status === "PENDING" ? (
                  <>
                    <button
                      type="button"
                      onClick={() => acceptRequest.mutate(request.id)}
                      className="rounded-md bg-brand-600 px-3 py-1.5 text-xs font-medium text-white hover:bg-brand-700"
                    >
                      {t("booking.accept")}
                    </button>
                    <button
                      type="button"
                      onClick={() => declineRequest.mutate(request.id)}
                      className="rounded-md border border-gray-300 px-3 py-1.5 text-xs font-medium text-gray-700 hover:bg-gray-50"
                    >
                      {t("booking.decline")}
                    </button>
                  </>
                ) : (
                  <span className={`rounded-full px-2 py-0.5 text-xs font-medium ${STATUS_COLORS[request.status]}`}>
                    {t(`booking.status.${request.status}`)}
                  </span>
                )}
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
