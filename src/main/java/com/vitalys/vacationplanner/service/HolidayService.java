package com.vitalys.vacationplanner.service;

import com.vitalys.vacationplanner.client.NagerClient;
import com.vitalys.vacationplanner.model.Holiday;
import com.vitalys.vacationplanner.repository.HolidayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HolidayService implements HolidayProvider {

    private final HolidayRepository holidayRepository;
    private final NagerClient nagerClient;

    public List<Holiday> findByCountryCode(String countryCode) {
        return holidayRepository.findByCountryCode(countryCode);
    }

    public List<Holiday> findByCountryCodeAndYear(String countryCode, int year) {
        return holidayRepository.findByCountryCodeAndYear(countryCode, year);
    }

    /**
     * Returns holidays for the given country and year.
     * If not yet stored, fetches from the Nager public holidays API and persists them first.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<Holiday> fetchAndSaveIfAbsent(String countryCode, int year) {
        List<Holiday> existing = holidayRepository.findByCountryCodeAndYear(countryCode, year);
        if (!existing.isEmpty()) {
            return existing;
        }

        List<Holiday> holidays = nagerClient.getPublicHolidays(year, countryCode).stream()
                .map(h -> new Holiday(null, h.countryCode(), LocalDate.parse(h.date()), h.name()))
                .toList();

        return holidayRepository.saveAll(holidays);
    }

    @Transactional
    public Holiday save(Holiday holiday) {
        return holidayRepository.save(holiday);
    }

    @Transactional
    public List<Holiday> saveAll(Iterable<Holiday> holidays) {
        return holidayRepository.saveAll(holidays);
    }
}
