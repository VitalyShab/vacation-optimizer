package com.vitalys.vacationplanner.dto;

import java.time.LocalDate;

public record BridgeSuggestion(
        LocalDate startDate,
        LocalDate endDate,
        LocalDate holidayDate,
        String holidayName,
        int ptoDays,
        int totalDays
) {}
