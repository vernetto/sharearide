package com.sharearide.city;

import com.sharearide.common.CreatedAtEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "cities")
@Getter
@Setter
@NoArgsConstructor
public class City extends CreatedAtEntity {

    @Column(nullable = false)
    private String name;

    /** ISO 3166-1 alpha-2: currently "CH" or "IT". */
    @Column(nullable = false, length = 2)
    private String country;

    @Column(nullable = false)
    private String region;

    private Integer population;

    private Double latitude;

    private Double longitude;

    /** Lower-cased, accent-stripped copy of {@link #name} for trigram search. */
    @Column(name = "search_name", nullable = false)
    private String searchName;
}
