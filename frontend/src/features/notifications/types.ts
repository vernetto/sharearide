export type NotificationType =
  | "NEW_MESSAGE"
  | "BOOKING_REQUEST_RECEIVED"
  | "BOOKING_REQUEST_ACCEPTED"
  | "BOOKING_REQUEST_DECLINED"
  | "NEW_MATCHING_RIDE_OFFER";

export type NotificationReferenceType = "THREAD" | "RIDE_OFFER" | "BOOKING_REQUEST";

export interface NotificationResponse {
  id: string;
  type: NotificationType;
  referenceType: NotificationReferenceType;
  referenceId: string;
  payload: Record<string, unknown>;
  read: boolean;
  createdAt: string;
}
