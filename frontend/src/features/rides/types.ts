import type { CityResponse } from "../city/types";

export type RideOfferStatus = "ACTIVE" | "CANCELLED";

export interface RideOfferDriver {
  id: string;
  displayName: string;
  avatarUrl: string | null;
}

export interface RideOfferResponse {
  id: string;
  communityId: string;
  driver: RideOfferDriver;
  originCity: CityResponse;
  destinationCity: CityResponse;
  departureDate: string;
  departureTime: string;
  seatsTotal: number;
  seatsAvailable: number;
  notes: string | null;
  status: RideOfferStatus;
  past: boolean;
  createdAt: string;
}

export interface CreateRideOfferInput {
  originCityId: string;
  destinationCityId: string;
  departureDate: string;
  departureTime: string;
  seatsTotal: number;
  notes?: string;
}

export interface UpdateRideOfferInput {
  departureDate?: string;
  departureTime?: string;
  seatsTotal?: number;
  notes?: string;
}

export interface RideOfferFilters {
  originCityId?: string;
  destinationCityId?: string;
  date?: string;
  includePast?: boolean;
}
