package com.sharearide.ride;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

public final class RideOfferSpecifications {

    private RideOfferSpecifications() {}

    public static Specification<RideOffer> filter(
            UUID communityId, UUID originCityId, UUID destinationCityId, LocalDate date, boolean includePast) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("community").get("id"), communityId));
            predicates.add(cb.equal(root.get("status"), RideOfferStatus.ACTIVE));
            if (originCityId != null) {
                predicates.add(cb.equal(root.get("originCity").get("id"), originCityId));
            }
            if (destinationCityId != null) {
                predicates.add(cb.equal(root.get("destinationCity").get("id"), destinationCityId));
            }
            if (date != null) {
                predicates.add(cb.equal(root.get("departureDate"), date));
            }
            if (!includePast) {
                LocalDateTime now = LocalDateTime.now();
                predicates.add(cb.or(
                        cb.greaterThan(root.get("departureDate"), now.toLocalDate()),
                        cb.and(
                                cb.equal(root.get("departureDate"), now.toLocalDate()),
                                cb.greaterThanOrEqualTo(root.get("departureTime"), now.toLocalTime()))));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
