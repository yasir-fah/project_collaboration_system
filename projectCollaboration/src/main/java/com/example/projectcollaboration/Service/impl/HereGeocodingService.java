package com.example.projectcollaboration.Service.impl;

import com.example.projectcollaboration.Service.GeocodeResult;
import com.example.projectcollaboration.Service.GeocodingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import com.fasterxml.jackson.databind.JsonNode;

@Service
@RequiredArgsConstructor
public class HereGeocodingService implements GeocodingService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${here.api.key}")
    private String apiKey;

    @Override
    public GeocodeResult geocodeCityDistrict(String city, String district, String countryCode) {
        String cc = (countryCode == null || countryCode.isBlank()) ? "SAU" : countryCode;
        String q = district + " " + city + " " + cc;

        String url = UriComponentsBuilder.fromHttpUrl("https://geocode.search.hereapi.com/v1/geocode")
                .queryParam("q", q)
                .queryParam("limit", 1)
                .queryParam("apiKey", apiKey)
                .toUriString();

        ResponseEntity<JsonNode> resp = restTemplate.exchange(url, HttpMethod.GET, null, JsonNode.class);
        JsonNode items = resp.getBody().path("items");
        if (!items.isArray() || items.size() == 0)
            throw new RuntimeException("No geocoding results for: " + q);

        JsonNode first = items.get(0);
        JsonNode addr = first.path("address");
        JsonNode pos  = first.path("position");

        return new GeocodeResult(
                pos.path("lat").asDouble(),
                pos.path("lng").asDouble(),
                addr.path("city").asText(null),
                addr.path("district").asText(null),
                addr.path("county").asText(null),      // HERE uses 'county' as region in KSA
                addr.path("countryCode").asText(null),
                addr.path("label").asText(null),
                first.path("id").asText(null)
        );
    }
}
