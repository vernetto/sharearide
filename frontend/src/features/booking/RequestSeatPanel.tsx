import { useId, useState } from "react";
import { Link } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { ApiError } from "../../lib/apiClient";
import { useCreateBookingRequest, useMyBookingRequests } from "./api";
import type { RideOfferResponse } from "../rides/types";

export function RequestSeatPanel({ ride }: { ride: RideOfferResponse }) {
  const { t } = useTranslation();
  const seatsId = useId();
  const messageId = useId();
  const [seatsRequested, setSeatsRequested] = useState(1);
  const [message, setMessage] = useState("");
  const [error, setError] = useState<string | null>(null);

  const { data: myRequests } = useMyBookingRequests();
  const createBookingRequest = useCreateBookingRequest(ride.id);

  const existingRequest = myRequests?.content.find((request) => request.rideOfferId === ride.id);
  const hasActiveRequest = existingRequest && (existingRequest.status === "PENDING" || existingRequest.status === "ACCEPTED");

  function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    setError(null);
    createBookingRequest.mutate(
      { seatsRequested, message: message.trim() || undefined },
      { onError: (err) => setError(err instanceof ApiError ? err.message : t("common.error")) },
    );
  }

  if (existingRequest && hasActiveRequest) {
    return (
      <div className="rounded-lg border border-gray-200 bg-white p-4">
        <h2 className="font-semibold text-gray-900">{t("booking.yourRequest")}</h2>
        <p className="mt-1 text-sm text-gray-600">
          {t(`booking.status.${existingRequest.status}`)} &middot;{" "}
          {t("booking.seatsRequestedLabel", { count: existingRequest.seatsRequested })}
        </p>
        <Link to={`/inbox/${existingRequest.threadId}`} className="mt-2 inline-block text-sm text-brand-600 hover:underline">
          {t("booking.viewConversation")}
        </Link>
      </div>
    );
  }

  if (ride.seatsAvailable === 0) {
    return (
      <div className="rounded-lg border border-gray-200 bg-white p-4 text-sm text-gray-500">{t("booking.fullyBooked")}</div>
    );
  }

  return (
    <form onSubmit={handleSubmit} className="space-y-4 rounded-lg border border-gray-200 bg-white p-4">
      <h2 className="font-semibold text-gray-900">{t("booking.requestSeat")}</h2>
      <div>
        <label htmlFor={seatsId} className="block text-sm font-medium text-gray-700">
          {t("booking.seatsRequested")}
        </label>
        <input
          id={seatsId}
          type="number"
          min={1}
          max={ride.seatsAvailable}
          value={seatsRequested}
          onChange={(event) => setSeatsRequested(Number(event.target.value))}
          className="mt-1 w-24 rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
      </div>
      <div>
        <label htmlFor={messageId} className="block text-sm font-medium text-gray-700">
          {t("booking.messageOptional")}
        </label>
        <textarea
          id={messageId}
          value={message}
          onChange={(event) => setMessage(event.target.value)}
          placeholder={t("booking.messagePlaceholder")}
          rows={2}
          className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
      </div>
      {error && <p className="text-sm text-red-600">{error}</p>}
      <button
        type="submit"
        disabled={createBookingRequest.isPending}
        className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700 disabled:opacity-50"
      >
        {createBookingRequest.isPending ? t("booking.submitting") : t("booking.submit")}
      </button>
    </form>
  );
}
