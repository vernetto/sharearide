import type { NotificationResponse } from "./types";

/** Mirrors the backend's EmailTemplateService#linkFor so in-app and email links stay consistent. */
export function notificationLink(notification: NotificationResponse): string {
  switch (notification.referenceType) {
    case "THREAD":
      return `/inbox/${notification.referenceId}`;
    case "BOOKING_REQUEST":
      return "/inbox";
    case "RIDE_OFFER": {
      const communityId = notification.payload.communityId;
      return typeof communityId === "string"
        ? `/communities/${communityId}/ride-offers/${notification.referenceId}`
        : "/communities";
    }
    default:
      return "/communities";
  }
}
