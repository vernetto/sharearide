import { useNavigate, useParams } from "react-router-dom";
import { RideOfferForm } from "../features/rides/RideOfferForm";

export function RideOfferFormPage() {
  const { communityId } = useParams();
  const navigate = useNavigate();

  if (!communityId) {
    return null;
  }

  return (
    <RideOfferForm
      communityId={communityId}
      onSuccess={(rideOfferId) => navigate(`/communities/${communityId}/ride-offers/${rideOfferId}`)}
    />
  );
}
