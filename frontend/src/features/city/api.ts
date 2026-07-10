import { useQuery } from "@tanstack/react-query";
import { api } from "../../lib/apiClient";
import type { CityResponse } from "./types";

export function useCitySearch(query: string, country?: string) {
  return useQuery({
    queryKey: ["cities", query, country],
    queryFn: () => api.get<CityResponse[]>("/api/cities", { query, country, limit: 8 }),
    enabled: query.trim().length > 0,
    staleTime: 60_000,
  });
}
