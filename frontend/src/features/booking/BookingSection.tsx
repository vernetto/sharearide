import type { RideOfferResponse } from "../rides/types";
import { RequestSeatPanel } from "./RequestSeatPanel";
import { DriverBookingRequestsPanel } from "./DriverBookingRequestsPanel";

export function BookingSection({ ride, isDriver }: { ride: RideOfferResponse; isDriver: boolean }) {
  if (ride.status === "CANCELLED") {
    return null;
  }
  return isDriver ? <DriverBookingRequestsPanel rideOfferId={ride.id} /> : <RequestSeatPanel ride={ride} />;
}
