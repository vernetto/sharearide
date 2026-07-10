import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "../../lib/apiClient";
import type { CreateSavedSearchAlertInput, SavedSearchAlertResponse } from "./types";

export function useMyAlerts() {
  return useQuery({
    queryKey: ["alerts", "mine"],
    queryFn: () => api.get<SavedSearchAlertResponse[]>("/api/alerts/mine"),
  });
}

function useInvalidateAlerts() {
  const queryClient = useQueryClient();
  return () => queryClient.invalidateQueries({ queryKey: ["alerts"] });
}

export function useCreateAlert(communityId: string) {
  const invalidate = useInvalidateAlerts();
  return useMutation({
    mutationFn: (input: CreateSavedSearchAlertInput) =>
      api.post<SavedSearchAlertResponse>(`/api/communities/${communityId}/alerts`, input),
    onSuccess: invalidate,
  });
}

export function useToggleAlertActive() {
  const invalidate = useInvalidateAlerts();
  return useMutation({
    mutationFn: ({ id, active }: { id: string; active: boolean }) =>
      api.patch<SavedSearchAlertResponse>(`/api/alerts/${id}`, { active }),
    onSuccess: invalidate,
  });
}

export function useDeleteAlert() {
  const invalidate = useInvalidateAlerts();
  return useMutation({
    mutationFn: (id: string) => api.delete<void>(`/api/alerts/${id}`),
    onSuccess: invalidate,
  });
}
