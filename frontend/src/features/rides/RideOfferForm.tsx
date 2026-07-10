import { useId, useState } from "react";
import { useTranslation } from "react-i18next";
import { CityAutocomplete } from "../city/CityAutocomplete";
import type { CityResponse } from "../city/types";
import { ApiError } from "../../lib/apiClient";
import { useCreateRideOffer } from "./api";

export function RideOfferForm({ communityId, onSuccess }: { communityId: string; onSuccess: (rideOfferId: string) => void }) {
  const { t } = useTranslation();
  const dateId = useId();
  const timeId = useId();
  const seatsTotalId = useId();
  const notesId = useId();
  const [originCity, setOriginCity] = useState<CityResponse | null>(null);
  const [destinationCity, setDestinationCity] = useState<CityResponse | null>(null);
  const [date, setDate] = useState("");
  const [time, setTime] = useState("");
  const [seatsTotal, setSeatsTotal] = useState(1);
  const [notes, setNotes] = useState("");
  const [error, setError] = useState<string | null>(null);
  const createRideOffer = useCreateRideOffer(communityId);

  function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    setError(null);
    if (!originCity || !destinationCity || !date || !time) {
      return;
    }
    if (originCity.id === destinationCity.id) {
      setError(t("ride.form.sameCityError"));
      return;
    }
    createRideOffer.mutate(
      {
        originCityId: originCity.id,
        destinationCityId: destinationCity.id,
        departureDate: date,
        departureTime: `${time}:00`,
        seatsTotal,
        notes: notes.trim() || undefined,
      },
      {
        onSuccess: (ride) => onSuccess(ride.id),
        onError: (err) => setError(err instanceof ApiError ? err.message : t("common.error")),
      },
    );
  }

  return (
    <form onSubmit={handleSubmit} className="max-w-lg space-y-4 rounded-lg border border-gray-200 bg-white p-6">
      <h1 className="text-lg font-bold text-gray-900">{t("ride.form.title")}</h1>
      <CityAutocomplete label={t("ride.from")} value={originCity} onChange={setOriginCity} />
      <CityAutocomplete label={t("ride.to")} value={destinationCity} onChange={setDestinationCity} />
      <div className="grid grid-cols-2 gap-4">
        <div>
          <label htmlFor={dateId} className="block text-sm font-medium text-gray-700">
            {t("ride.date")}
          </label>
          <input
            id={dateId}
            type="date"
            required
            value={date}
            onChange={(event) => setDate(event.target.value)}
            className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
          />
        </div>
        <div>
          <label htmlFor={timeId} className="block text-sm font-medium text-gray-700">
            {t("ride.time")}
          </label>
          <input
            id={timeId}
            type="time"
            required
            value={time}
            onChange={(event) => setTime(event.target.value)}
            className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
          />
        </div>
      </div>
      <div>
        <label htmlFor={seatsTotalId} className="block text-sm font-medium text-gray-700">
          {t("ride.form.seatsTotal")}
        </label>
        <input
          id={seatsTotalId}
          type="number"
          min={1}
          max={8}
          required
          value={seatsTotal}
          onChange={(event) => setSeatsTotal(Number(event.target.value))}
          className="mt-1 w-24 rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
      </div>
      <div>
        <label htmlFor={notesId} className="block text-sm font-medium text-gray-700">
          {t("ride.notes")}
        </label>
        <textarea
          id={notesId}
          value={notes}
          onChange={(event) => setNotes(event.target.value)}
          placeholder={t("ride.notesPlaceholder")}
          rows={3}
          className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
      </div>
      {error && <p className="text-sm text-red-600">{error}</p>}
      <button
        type="submit"
        disabled={createRideOffer.isPending}
        className="w-full rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700 disabled:opacity-50"
      >
        {createRideOffer.isPending ? t("ride.form.submitting") : t("ride.form.submit")}
      </button>
    </form>
  );
}
