import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "../../lib/apiClient";
import type { PageResponse } from "../../types/api";
import type {
  CreateRideOfferInput,
  RideOfferFilters,
  RideOfferResponse,
  UpdateRideOfferInput,
} from "./types";

export function useRideOffers(communityId: string | undefined, filters: RideOfferFilters) {
  return useQuery({
    queryKey: ["ride-offers", communityId, filters],
    queryFn: () =>
      api.get<PageResponse<RideOfferResponse>>(`/api/communities/${communityId}/ride-offers`, {
        originCityId: filters.originCityId,
        destinationCityId: filters.destinationCityId,
        date: filters.date,
        includePast: filters.includePast,
        size: 30,
        sort: "departureDate,asc",
      }),
    enabled: Boolean(communityId),
  });
}

export function useRideOffer(rideOfferId: string | undefined) {
  return useQuery({
    queryKey: ["ride-offers", "detail", rideOfferId],
    queryFn: () => api.get<RideOfferResponse>(`/api/ride-offers/${rideOfferId}`),
    enabled: Boolean(rideOfferId),
  });
}

export function useCreateRideOffer(communityId: string | undefined) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (input: CreateRideOfferInput) =>
      api.post<RideOfferResponse>(`/api/communities/${communityId}/ride-offers`, input),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["ride-offers", communityId] }),
  });
}

export function useUpdateRideOffer(rideOfferId: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (input: UpdateRideOfferInput) => api.patch<RideOfferResponse>(`/api/ride-offers/${rideOfferId}`, input),
    onSuccess: (updated) => {
      queryClient.invalidateQueries({ queryKey: ["ride-offers", updated.communityId] });
      queryClient.invalidateQueries({ queryKey: ["ride-offers", "detail", rideOfferId] });
    },
  });
}

export function useCancelRideOffer(rideOfferId: string, communityId: string | undefined) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: () => api.delete<void>(`/api/ride-offers/${rideOfferId}`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["ride-offers", communityId] });
      queryClient.invalidateQueries({ queryKey: ["ride-offers", "detail", rideOfferId] });
    },
  });
}
