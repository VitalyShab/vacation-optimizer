package com.vitalys.vacationplanner.client;

import com.vitalys.vacationplanner.dto.NagerCountryResponse;
import com.vitalys.vacationplanner.dto.NagerHolidayResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class NagerClient {

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://date.nager.at/api/v3/")
            .build();

    public List<NagerCountryResponse> getAvailableCountries() {
        return Optional.ofNullable(restClient.get()
                        .uri("/AvailableCountries")
                        .retrieve()
                        .body(NagerCountryResponse[].class))
                .map(Arrays::asList)
                .orElse(List.of());
    }

    public List<NagerHolidayResponse> getPublicHolidays(int year, String countryCode) {
        return Optional.ofNullable(restClient.get()
                        .uri("/publicholidays/{year}/{countryCode}", year, countryCode)
                        .retrieve()
                        .body(NagerHolidayResponse[].class))
                .map(Arrays::asList)
                .orElse(List.of());
    }
}
