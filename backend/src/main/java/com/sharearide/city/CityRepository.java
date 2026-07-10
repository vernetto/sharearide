package com.sharearide.city;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CityRepository extends JpaRepository<City, UUID> {

    /**
     * Autocomplete search. Relies on the {@code idx_cities_search_name_trgm} GIN/pg_trgm index to
     * serve the leading-wildcard ILIKE efficiently, ranked by population as a popularity proxy.
     */
    @Query(
            value =
                    "SELECT * FROM cities "
                            + "WHERE (:country IS NULL OR country = :country) "
                            + "AND (:query IS NULL OR search_name ILIKE CONCAT('%', :query, '%')) "
                            + "ORDER BY population DESC NULLS LAST, name ASC "
                            + "LIMIT :limit",
            nativeQuery = true)
    List<City> search(@Param("query") String query, @Param("country") String country, @Param("limit") int limit);
}
