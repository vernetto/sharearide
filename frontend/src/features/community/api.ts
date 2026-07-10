import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "../../lib/apiClient";
import type { PageResponse } from "../../types/api";
import type { CommunityMemberResponse, CommunityResponse, CreateCommunityInput } from "./types";

export function useMyCommunities() {
  return useQuery({
    queryKey: ["communities", "mine"],
    queryFn: () => api.get<CommunityResponse[]>("/api/communities/mine"),
  });
}

export function usePublicCommunities(query: string) {
  return useQuery({
    queryKey: ["communities", "public", query],
    queryFn: () => api.get<PageResponse<CommunityResponse>>("/api/communities/public", { query, size: 20 }),
  });
}

export function useCommunity(communityId: string | undefined) {
  return useQuery({
    queryKey: ["communities", communityId],
    queryFn: () => api.get<CommunityResponse>(`/api/communities/${communityId}`),
    enabled: Boolean(communityId),
  });
}

export function useCommunityMembers(communityId: string | undefined) {
  return useQuery({
    queryKey: ["communities", communityId, "members"],
    queryFn: () =>
      api.get<PageResponse<CommunityMemberResponse>>(`/api/communities/${communityId}/members`, { size: 100 }),
    enabled: Boolean(communityId),
  });
}

export function useCreateCommunity() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (input: CreateCommunityInput) => api.post<CommunityResponse>("/api/communities", input),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["communities"] }),
  });
}

export function useJoinByInviteCode() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (inviteCode: string) => api.post<CommunityResponse>("/api/communities/join", { inviteCode }),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["communities"] }),
  });
}

export function useJoinPublicCommunity() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (communityId: string) => api.post<CommunityResponse>(`/api/communities/${communityId}/join`),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ["communities"] }),
  });
}
