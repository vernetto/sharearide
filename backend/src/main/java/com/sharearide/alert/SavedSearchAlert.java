package com.sharearide.alert;

import com.sharearide.city.City;
import com.sharearide.common.BaseEntity;
import com.sharearide.community.Community;
import com.sharearide.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "saved_search_alerts")
@Getter
@Setter
@NoArgsConstructor
public class SavedSearchAlert extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_id", nullable = false)
    private Community community;

    /** Null means "any origin city". */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "origin_city_id")
    private City originCity;

    /** Null means "any destination city". */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_city_id")
    private City destinationCity;

    /** Null means "any date". */
    @Column(name = "ride_date")
    private LocalDate rideDate;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;
}
