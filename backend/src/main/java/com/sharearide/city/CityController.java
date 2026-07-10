package com.sharearide.city;

import com.sharearide.city.dto.CityResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cities")
public class CityController {

    private final CityService cityService;

    public CityController(CityService cityService) {
        this.cityService = cityService;
    }

    @GetMapping
    public List<CityResponse> search(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String country,
            @RequestParam(defaultValue = "10") int limit) {
        return cityService.search(query, country, limit);
    }
}
