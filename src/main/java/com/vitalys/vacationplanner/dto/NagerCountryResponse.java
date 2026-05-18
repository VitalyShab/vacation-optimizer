package com.vitalys.vacationplanner.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NagerCountryResponse(
        String countryCode,
        String name
) {}
