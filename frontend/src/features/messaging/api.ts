import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "../../lib/apiClient";
import type { PageResponse } from "../../types/api";
import type { MessageResponse, MessageThreadResponse } from "./types";

export function useMyThreads() {
  return useQuery({
    queryKey: ["threads", "mine"],
    queryFn: () => api.get<PageResponse<MessageThreadResponse>>("/api/threads/mine", { size: 50 }),
  });
}

export function useThread(threadId: string | undefined) {
  return useQuery({
    queryKey: ["threads", threadId],
    queryFn: () => api.get<MessageThreadResponse>(`/api/threads/${threadId}`),
    enabled: Boolean(threadId),
  });
}

const MESSAGE_POLL_INTERVAL_MS = 6000;

export function useThreadMessages(threadId: string | undefined) {
  return useQuery({
    queryKey: ["threads", threadId, "messages"],
    queryFn: () => api.get<PageResponse<MessageResponse>>(`/api/threads/${threadId}/messages`, { size: 100 }),
    enabled: Boolean(threadId),
    refetchInterval: MESSAGE_POLL_INTERVAL_MS,
  });
}

export function useSendMessage(threadId: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (body: string) => api.post<MessageResponse>(`/api/threads/${threadId}/messages`, { body }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["threads", threadId, "messages"] });
      queryClient.invalidateQueries({ queryKey: ["threads", "mine"] });
    },
  });
}

export function useMarkThreadRead(threadId: string) {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: () => api.post<void>(`/api/threads/${threadId}/read`),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["threads"] });
    },
  });
}
