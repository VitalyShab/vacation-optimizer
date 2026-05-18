package com.vitalys.vacationplanner.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record OptimizeRequest(
        @NotBlank String country,
        @Min(2000) @Max(2100) int year,
        @Min(1) @Max(365) int ptoDays,
        @Min(1) @Max(365) int vacationAmount
) {}
