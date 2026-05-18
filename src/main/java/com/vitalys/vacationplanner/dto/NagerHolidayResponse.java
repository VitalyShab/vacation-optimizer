package com.vitalys.vacationplanner.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NagerHolidayResponse(
        String date,
        String name,
        String countryCode
) {}
