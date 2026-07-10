package com.sharearide.ride;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface RideOfferRepository extends JpaRepository<RideOffer, UUID>, JpaSpecificationExecutor<RideOffer> {}
