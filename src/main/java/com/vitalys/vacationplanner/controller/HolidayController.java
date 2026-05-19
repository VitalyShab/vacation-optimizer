package com.vitalys.vacationplanner.controller;

import com.vitalys.vacationplanner.model.Holiday;
import com.vitalys.vacationplanner.service.HolidayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HolidayController {

    private final HolidayService holidayService;

    @GetMapping("/holidays")
    public ResponseEntity<List<Holiday>> getHolidays(
            @RequestParam String country,
            @RequestParam int year) {
        return ResponseEntity.ok(holidayService.fetchAndSaveIfAbsent(country, year));
    }
}
