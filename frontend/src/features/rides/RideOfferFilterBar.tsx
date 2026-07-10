import { useTranslation } from "react-i18next";
import { CityAutocomplete } from "../city/CityAutocomplete";
import type { CityResponse } from "../city/types";

export interface RideOfferFilterState {
  originCity: CityResponse | null;
  destinationCity: CityResponse | null;
  date: string;
  includePast: boolean;
}

interface RideOfferFilterBarProps {
  value: RideOfferFilterState;
  onChange: (value: RideOfferFilterState) => void;
}

export function RideOfferFilterBar({ value, onChange }: RideOfferFilterBarProps) {
  const { t } = useTranslation();

  const hasFilters = value.originCity || value.destinationCity || value.date || value.includePast;

  return (
    <div className="grid grid-cols-1 gap-4 rounded-lg border border-gray-200 bg-white p-4 sm:grid-cols-4">
      <CityAutocomplete
        label={t("ride.filter.origin")}
        value={value.originCity}
        onChange={(city) => onChange({ ...value, originCity: city })}
      />
      <CityAutocomplete
        label={t("ride.filter.destination")}
        value={value.destinationCity}
        onChange={(city) => onChange({ ...value, destinationCity: city })}
      />
      <div>
        <label className="block text-sm font-medium text-gray-700">{t("ride.filter.date")}</label>
        <input
          type="date"
          value={value.date}
          onChange={(event) => onChange({ ...value, date: event.target.value })}
          className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm"
        />
      </div>
      <div className="flex flex-col justify-end gap-2">
        <label className="flex items-center gap-2 text-sm text-gray-600">
          <input
            type="checkbox"
            checked={value.includePast}
            onChange={(event) => onChange({ ...value, includePast: event.target.checked })}
          />
          {t("ride.filter.includePast")}
        </label>
        {hasFilters && (
          <button
            type="button"
            onClick={() => onChange({ originCity: null, destinationCity: null, date: "", includePast: false })}
            className="text-left text-sm text-brand-600 hover:underline"
          >
            {t("ride.filter.clear")}
          </button>
        )}
      </div>
    </div>
  );
}
