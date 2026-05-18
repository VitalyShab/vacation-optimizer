package com.vitalys.vacationplanner.dto;

import java.time.LocalDate;

public record VacationSuggestion(
        LocalDate startDate,
        LocalDate endDate,
        int ptoUsed,
        int totalDaysOff,
        double efficiency
) {}
