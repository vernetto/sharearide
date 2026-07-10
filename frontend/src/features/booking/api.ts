import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "../../lib/apiClient";
import type { PageResponse } from "../../types/api";
import type { BookingRequestResponse, CreateBookingRequestInput } from "./types";

export function useBookingRequestsForRide(rideOfferId: string, enabled: boolean) {
  return useQuery({
    queryKey: ["booking-requests", "ride", rideOfferId],
    queryFn: () => api.get<BookingRequestResponse[]>(`/api/ride-offers/${rideOfferId}/booking-requests`),
    enabled,
  });
}

export function useMyBookingRequests() {
  return useQuery({
    queryKey: ["booking-requests", "mine"],
    queryFn: () => api.get<PageResponse<BookingRequestResponse>>("/api/booking-requests/mine", { size: 100 }),
  });
}

function useInvalidateBookingRequests(rideOfferId: string) {
  const queryClient = useQueryClient();
  return () => {
    queryClient.invalidateQueries({ queryKey: ["booking-requests"] });
    queryClient.invalidateQueries({ queryKey: ["ride-offers", "detail", rideOfferId] });
    queryClient.invalidateQueries({ queryKey: ["threads"] });
  };
}

export function useCreateBookingRequest(rideOfferId: string) {
  const invalidate = useInvalidateBookingRequests(rideOfferId);
  return useMutation({
    mutationFn: (input: CreateBookingRequestInput) =>
      api.post<BookingRequestResponse>(`/api/ride-offers/${rideOfferId}/booking-requests`, input),
    onSuccess: invalidate,
  });
}

export function useAcceptBookingRequest(rideOfferId: string) {
  const invalidate = useInvalidateBookingRequests(rideOfferId);
  return useMutation({
    mutationFn: (bookingRequestId: string) =>
      api.post<BookingRequestResponse>(`/api/booking-requests/${bookingRequestId}/accept`),
    onSuccess: invalidate,
  });
}

export function useDeclineBookingRequest(rideOfferId: string) {
  const invalidate = useInvalidateBookingRequests(rideOfferId);
  return useMutation({
    mutationFn: (bookingRequestId: string) =>
      api.post<BookingRequestResponse>(`/api/booking-requests/${bookingRequestId}/decline`),
    onSuccess: invalidate,
  });
}

export function useCancelBookingRequest(rideOfferId: string) {
  const invalidate = useInvalidateBookingRequests(rideOfferId);
  return useMutation({
    mutationFn: (bookingRequestId: string) => api.post<void>(`/api/booking-requests/${bookingRequestId}/cancel`),
    onSuccess: invalidate,
  });
}
