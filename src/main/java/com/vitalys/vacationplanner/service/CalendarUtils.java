package com.vitalys.vacationplanner.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

final class CalendarUtils {

    private CalendarUtils() {}

    static boolean isWeekday(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        return dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY;
    }

    static boolean isWorkingDay(LocalDate date, Set<LocalDate> holidays) {
        return isWeekday(date) && !holidays.contains(date);
    }

    static int countWorkingDays(LocalDate from, LocalDate toExclusive, Set<LocalDate> holidays) {
        int count = 0;
        LocalDate d = from;
        while (d.isBefore(toExclusive)) {
            if (isWorkingDay(d, holidays)) count++;
            d = d.plusDays(1);
        }
        return count;
    }
}
