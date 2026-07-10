export type BookingRequestStatus = "PENDING" | "ACCEPTED" | "DECLINED" | "CANCELLED";

export interface BookingRequestResponse {
  id: string;
  rideOfferId: string;
  threadId: string;
  requesterId: string;
  requesterName: string;
  requesterAvatarUrl: string | null;
  seatsRequested: number;
  status: BookingRequestStatus;
  respondedAt: string | null;
  createdAt: string;
}

export interface CreateBookingRequestInput {
  seatsRequested: number;
  message?: string;
}
