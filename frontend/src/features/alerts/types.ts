import type { CityResponse } from "../city/types";

export interface SavedSearchAlertResponse {
  id: string;
  communityId: string;
  originCity: CityResponse | null;
  destinationCity: CityResponse | null;
  rideDate: string | null;
  active: boolean;
  createdAt: string;
}

export interface CreateSavedSearchAlertInput {
  originCityId?: string;
  destinationCityId?: string;
  rideDate?: string;
}
