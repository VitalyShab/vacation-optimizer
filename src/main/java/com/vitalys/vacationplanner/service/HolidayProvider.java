package com.vitalys.vacationplanner.service;

import com.vitalys.vacationplanner.model.Holiday;

import java.util.List;

public interface HolidayProvider {
    List<Holiday> fetchAndSaveIfAbsent(String countryCode, int year);
}
