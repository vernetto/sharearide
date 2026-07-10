import { useEffect, useId, useState } from "react";
import { useCitySearch } from "./api";
import type { CityResponse } from "./types";

interface CityAutocompleteProps {
  label: string;
  value: CityResponse | null;
  onChange: (city: CityResponse | null) => void;
  placeholder?: string;
}

function labelFor(city: CityResponse | null): string {
  return city ? `${city.name}, ${city.region}` : "";
}

export function CityAutocomplete({ label, value, onChange, placeholder }: CityAutocompleteProps) {
  const inputId = useId();
  const [query, setQuery] = useState(labelFor(value));
  const [debouncedQuery, setDebouncedQuery] = useState(query);
  const [isOpen, setIsOpen] = useState(false);

  // Sync `query` when the `value` prop changes identity (e.g. cleared by a parent), following
  // React's documented render-time state adjustment pattern instead of an effect + setState,
  // which would cost an extra render pass.
  const [syncedValue, setSyncedValue] = useState(value);
  if (value !== syncedValue) {
    setSyncedValue(value);
    setQuery(labelFor(value));
  }

  useEffect(() => {
    const timer = setTimeout(() => setDebouncedQuery(query), 250);
    return () => clearTimeout(timer);
  }, [query]);

  const { data: results = [], isFetching } = useCitySearch(debouncedQuery);

  return (
    <div className="relative">
      <label htmlFor={inputId} className="block text-sm font-medium text-gray-700">
        {label}
      </label>
      <input
        id={inputId}
        type="text"
        value={query}
        placeholder={placeholder}
        autoComplete="off"
        onChange={(event) => {
          setQuery(event.target.value);
          onChange(null);
          setIsOpen(true);
        }}
        onFocus={() => setIsOpen(true)}
        onBlur={() => setTimeout(() => setIsOpen(false), 150)}
        className="mt-1 w-full rounded-md border border-gray-300 px-3 py-2 text-sm focus:border-brand-500 focus:outline-none focus:ring-1 focus:ring-brand-500"
      />
      {isOpen && !isFetching && results.length > 0 && (
        <ul className="absolute z-10 mt-1 max-h-56 w-full overflow-auto rounded-md border border-gray-200 bg-white text-sm shadow-lg">
          {results.map((city) => (
            <li key={city.id}>
              <button
                type="button"
                onMouseDown={() => {
                  onChange(city);
                  setIsOpen(false);
                }}
                className="block w-full px-3 py-2 text-left hover:bg-brand-50"
              >
                {city.name} <span className="text-gray-400">({city.region}, {city.country})</span>
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
