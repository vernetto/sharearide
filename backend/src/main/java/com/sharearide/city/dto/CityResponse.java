package com.sharearide.city.dto;

import com.sharearide.city.City;
import java.util.UUID;

public record CityResponse(UUID id, String name, String country, String region, Integer population) {

    public static CityResponse from(City city) {
        return new CityResponse(city.getId(), city.getName(), city.getCountry(), city.getRegion(), city.getPopulation());
    }
}
