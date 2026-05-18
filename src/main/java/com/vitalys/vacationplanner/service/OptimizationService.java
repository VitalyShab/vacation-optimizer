package com.vitalys.vacationplanner.service;

import com.vitalys.vacationplanner.dto.VacationSuggestion;
import com.vitalys.vacationplanner.model.Holiday;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OptimizationService {

    private final HolidayProvider holidayProvider;

    public List<VacationSuggestion> optimize(String countryCode, int year, int ptoBudget, int vacationAmount) {
        Set<LocalDate> holidays = resolveWeekdayHolidays(countryCode, year);
        List<LocalDate> allDates = LocalDate.of(year, 1, 1)
                .datesUntil(LocalDate.of(year + 1, 1, 1))
                .toList();
        List<VacationSuggestion> candidates = generateCandidateWindows(allDates, holidays, ptoBudget);
        List<VacationSuggestion> ranked = rankAndFilterCandidates(candidates, ptoBudget, vacationAmount);
        return selectNonOverlapping(ranked, ptoBudget);
    }

    private Set<LocalDate> resolveWeekdayHolidays(String countryCode, int year) {
        return holidayProvider.fetchAndSaveIfAbsent(countryCode, year).stream()
                .map(Holiday::getDate)
                .filter(this::isWeekday)
                .collect(Collectors.toUnmodifiableSet());
    }

    private List<VacationSuggestion> generateCandidateWindows(List<LocalDate> allDates, Set<LocalDate> holidays, int ptoBudget) {
        var windows = new ArrayList<VacationSuggestion>();
        for (int i = 0; i < allDates.size(); i++) {
            int ptoUsed = 0;
            boolean windowContainsHoliday = false;
            for (int j = i; j < allDates.size(); j++) {
                LocalDate day = allDates.get(j);
                if (isWorkingDay(day, holidays)) ptoUsed++;
                if (holidays.contains(day)) windowContainsHoliday = true;
                if (ptoUsed > ptoBudget) break;
                if (ptoUsed > 0 && windowContainsHoliday) {
                    int totalDaysOff = j - i + 1;
                    double efficiency = (double) totalDaysOff / ptoUsed;
                    windows.add(new VacationSuggestion(allDates.get(i), day, ptoUsed, totalDaysOff, efficiency));
                }
            }
        }
        return windows;
    }

    private List<VacationSuggestion> rankAndFilterCandidates(List<VacationSuggestion> windows, int ptoBudget, int vacationAmount) {
        return windows.stream()
                .filter(d -> d.ptoUsed() <= ptoBudget / vacationAmount)
                .sorted(Comparator.comparingInt(VacationSuggestion::totalDaysOff).reversed()
                        .thenComparing(Comparator.comparingDouble(VacationSuggestion::efficiency).reversed())
                        .thenComparingInt(VacationSuggestion::ptoUsed))
                .toList();
    }

    private List<VacationSuggestion> selectNonOverlapping(List<VacationSuggestion> ranked, int ptoBudget) {
        var result = new ArrayList<VacationSuggestion>();
        int ptoOccupiedSum = 0;
        for (VacationSuggestion suggestion : ranked) {
            if (ptoOccupiedSum + suggestion.ptoUsed() > ptoBudget) continue;
            if (result.stream().anyMatch(s -> overlaps(suggestion, s))) continue;
            result.add(suggestion);
            ptoOccupiedSum += suggestion.ptoUsed();
        }
        return result;
    }

    private boolean overlaps(VacationSuggestion a, VacationSuggestion b) {
        return !a.startDate().isAfter(b.endDate()) && !a.endDate().isBefore(b.startDate());
    }

    private boolean isWorkingDay(LocalDate date, Set<LocalDate> holidays) {
        return isWeekday(date) && !holidays.contains(date);
    }

    private boolean isWeekday(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY;
    }
}
