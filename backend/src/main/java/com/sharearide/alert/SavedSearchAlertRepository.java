package com.sharearide.alert;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SavedSearchAlertRepository extends JpaRepository<SavedSearchAlert, UUID> {

    List<SavedSearchAlert> findByUserIdOrderByCreatedAtDesc(UUID userId);

    /** Nullable alert fields mean "any" — a null origin/destination/date matches every ride offer. */
    @Query(
            "SELECT a FROM SavedSearchAlert a WHERE a.community.id = :communityId AND a.active = true "
                    + "AND a.user.id <> :excludeUserId "
                    + "AND (a.originCity IS NULL OR a.originCity.id = :originCityId) "
                    + "AND (a.destinationCity IS NULL OR a.destinationCity.id = :destinationCityId) "
                    + "AND (a.rideDate IS NULL OR a.rideDate = :rideDate)")
    List<SavedSearchAlert> findMatching(
            @Param("communityId") UUID communityId,
            @Param("originCityId") UUID originCityId,
            @Param("destinationCityId") UUID destinationCityId,
            @Param("rideDate") LocalDate rideDate,
            @Param("excludeUserId") UUID excludeUserId);
}
