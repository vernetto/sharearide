package com.sharearide.city;

import com.sharearide.city.dto.CityResponse;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class CityService {

    private final CityRepository cityRepository;

    public CityService(CityRepository cityRepository) {
        this.cityRepository = cityRepository;
    }

    public List<CityResponse> search(String query, String country, int limit) {
        String normalizedQuery = (query == null || query.isBlank()) ? null : normalize(query);
        String normalizedCountry = (country == null || country.isBlank()) ? null : country.toUpperCase(Locale.ROOT);
        int cappedLimit = Math.max(1, Math.min(limit, 20));
        return cityRepository.search(normalizedQuery, normalizedCountry, cappedLimit).stream()
                .map(CityResponse::from)
                .toList();
    }

    /** Lower-cases and strips diacritics so "zurich" matches a city stored as "Zürich". */
    public static String normalize(String input) {
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
