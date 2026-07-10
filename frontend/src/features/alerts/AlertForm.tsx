import { useId, useState } from "react";
import { useTranslation } from "react-i18next";
import { useMyCommunities } from "../community/api";
import { CityAutocomplete } from "../city/CityAutocomplete";
import type { CityResponse } from "../city/types";
import { useCreateAlert } from "./api";

export function AlertForm() {
  const { t } = useTranslation();
  const communityId_ = useId();
  const dateId = useId();
  const { data: communities = [] } = useMyCommunities();

  const [communityId, setCommunityId] = useState("");
  const [originCity, setOriginCity] = useState<CityResponse | null>(null);
  const [destinationCity, setDestinationCity] = useState<CityResponse | null>(null);
  const [rideDate, setRideDate] = useState("");

  const selectedCommunityId = communityId || communities[0]?.id || "";
  const createAlert = useCreateAlert(selectedCommunityId);

  function handleSubmit(event: React.FormEvent) {
    event.preventDefault();
    if (!selectedCommunityId) {
      return;
    }
    createAlert.mutate(
      {
        originCityId: originCity?.id,
        destinationCityId: destinationCity?.id,
        rideDate: rideDate || undefined,
      },
      {
        onSuccess: () => {
          setOriginCity(null);
          setDestinationCity(null);
          setRideDate("");
        },
      },
    );
  }

  if (communities.length === 0) {
    return null;
  }

  return (
    <form onSubmit={handleSubmit} className="grid grid-cols-1 gap-4 rounded-lg border border-gray-200 bg-white p-4 sm:grid-cols-4">
      <div>
        <label htmlFor={communityId_} className="block text-sm font-medium text-gray-700">
          {t("alert.form.community")}
        </label>
        <select
          id={communityId_}
          value={selectedCommunityId}
          onChange={(event) => setCommunityId(event.target.value)}
          className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
        >
          {communities.map((community) => (
            <option key={community.id} value={community.id}>
              {community.name}
            </option>
          ))}
        </select>
      </div>
      <CityAutocomplete label={t("alert.form.origin")} value={originCity} onChange={setOriginCity} />
      <CityAutocomplete label={t("alert.form.destination")} value={destinationCity} onChange={setDestinationCity} />
      <div>
        <label htmlFor={dateId} className="block text-sm font-medium text-gray-700">
          {t("alert.form.date")}
        </label>
        <input
          id={dateId}
          type="date"
          value={rideDate}
          onChange={(event) => setRideDate(event.target.value)}
          className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
      </div>
      <div className="sm:col-span-4">
        <button
          type="submit"
          disabled={createAlert.isPending}
          className="rounded-md bg-brand-600 px-4 py-2 text-sm font-medium text-white hover:bg-brand-700 disabled:opacity-50"
        >
          {createAlert.isPending ? t("alert.form.submitting") : t("alert.form.submit")}
        </button>
      </div>
    </form>
  );
}
