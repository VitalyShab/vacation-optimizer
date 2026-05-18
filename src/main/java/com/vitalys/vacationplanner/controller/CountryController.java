package com.vitalys.vacationplanner.controller;

import com.vitalys.vacationplanner.client.NagerClient;
import com.vitalys.vacationplanner.dto.NagerCountryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CountryController {

    private final NagerClient nagerClient;

    @GetMapping("/countries")
    public ResponseEntity<List<NagerCountryResponse>> getAvailableCountries() {
        return ResponseEntity.ok(nagerClient.getAvailableCountries());
    }
}
