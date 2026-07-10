import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "../../lib/apiClient";
import type { PageResponse } from "../../types/api";
import type { NotificationResponse } from "./types";

const UNREAD_COUNT_POLL_INTERVAL_MS = 20000;

export function useUnreadNotificationCount() {
  return useQuery({
    queryKey: ["notifications", "unread-count"],
    queryFn: () => api.get<{ count: number }>("/api/notifications/unread-count"),
    refetchInterval: UNREAD_COUNT_POLL_INTERVAL_MS,
  });
}

export function useNotifications(unreadOnly: boolean) {
  return useQuery({
    queryKey: ["notifications", "list", unreadOnly],
    queryFn: () => api.get<PageResponse<NotificationResponse>>("/api/notifications", { unreadOnly, size: 30 }),
  });
}

function useInvalidateNotifications() {
  const queryClient = useQueryClient();
  return () => queryClient.invalidateQueries({ queryKey: ["notifications"] });
}

export function useMarkNotificationRead() {
  const invalidate = useInvalidateNotifications();
  return useMutation({
    mutationFn: (notificationId: string) => api.post<void>(`/api/notifications/${notificationId}/read`),
    onSuccess: invalidate,
  });
}

export function useMarkAllNotificationsRead() {
  const invalidate = useInvalidateNotifications();
  return useMutation({
    mutationFn: () => api.post<void>("/api/notifications/read-all"),
    onSuccess: invalidate,
  });
}
