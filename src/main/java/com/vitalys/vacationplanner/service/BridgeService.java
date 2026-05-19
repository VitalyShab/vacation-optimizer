package com.vitalys.vacationplanner.service;

import com.vitalys.vacationplanner.dto.BridgeSuggestion;
import com.vitalys.vacationplanner.model.Holiday;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BridgeService {

    private final HolidayProvider holidayProvider;

    public BridgeSuggestion findNextBridge(String countryCode) {
        LocalDate today = LocalDate.now();
        int year = today.getYear();

        Map<LocalDate, String> holidayMap = Stream.concat(
                        holidayProvider.fetchAndSaveIfAbsent(countryCode, year).stream(),
                        holidayProvider.fetchAndSaveIfAbsent(countryCode, year + 1).stream())
                .collect(Collectors.toMap(Holiday::getDate, Holiday::getName, (a, b) -> a));

        Set<LocalDate> holidayDates = holidayMap.keySet();

        return holidayMap.entrySet().stream()
                .filter(e -> e.getKey().isAfter(today))
                .filter(e -> CalendarUtils.isWeekday(e.getKey()))
                .sorted(Map.Entry.comparingByKey())
                .map(e -> bestBridgeForHoliday(e.getKey(), e.getValue(), holidayDates, today))
                .filter(b -> !b.startDate().isBefore(today))
                .min(Comparator.comparing(BridgeSuggestion::startDate)
                        .thenComparingInt(BridgeSuggestion::ptoDays))
                .orElseThrow(() -> new IllegalStateException("No upcoming bridge found for country: " + countryCode));
    }

    private BridgeSuggestion bestBridgeForHoliday(LocalDate holiday, String name, Set<LocalDate> allHolidays, LocalDate today) {
        LocalDate prevSat = precedingSaturday(holiday);
        int ptoBefore = CalendarUtils.countWorkingDays(prevSat.plusDays(2), holiday, allHolidays);
        int totalBefore = (int) (holiday.toEpochDay() - prevSat.toEpochDay() + 1);

        LocalDate nextSun = followingSunday(holiday);
        int ptoAfter = CalendarUtils.countWorkingDays(holiday.plusDays(1), nextSun.plusDays(1), allHolidays);
        int totalAfter = (int) (nextSun.toEpochDay() - holiday.toEpochDay() + 1);

        boolean beforeViable = !prevSat.isBefore(today);
        boolean afterViable = true;

        if (beforeViable && (!afterViable || ptoBefore < ptoAfter || (ptoBefore == ptoAfter && totalBefore >= totalAfter))) {
            return new BridgeSuggestion(prevSat, holiday, holiday, name, ptoBefore, totalBefore);
        }
        return new BridgeSuggestion(holiday, nextSun, holiday, name, ptoAfter, totalAfter);
    }

    private LocalDate precedingSaturday(LocalDate date) {
        LocalDate prevSaturday = date.minusDays(1);
        while (prevSaturday.getDayOfWeek() != DayOfWeek.SATURDAY) {
            prevSaturday = prevSaturday.minusDays(1);
        }
        return prevSaturday;
    }

    private LocalDate followingSunday(LocalDate date) {
        LocalDate nextSunday = date.plusDays(1);
        while (nextSunday.getDayOfWeek() != DayOfWeek.SUNDAY) {
            nextSunday = nextSunday.plusDays(1);
        }
        return nextSunday;
    }
}
