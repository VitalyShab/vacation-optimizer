package com.vitalys.vacationplanner.controller;

import com.vitalys.vacationplanner.dto.BridgeSuggestion;
import com.vitalys.vacationplanner.dto.OptimizeRequest;
import com.vitalys.vacationplanner.dto.VacationSuggestion;
import com.vitalys.vacationplanner.service.BridgeService;
import com.vitalys.vacationplanner.service.OptimizationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
public class OptimizationController {

    private final OptimizationService optimizationService;
    private final BridgeService bridgeService;

    @PostMapping("/optimize")
    public ResponseEntity<List<VacationSuggestion>> optimize(@Valid @RequestBody OptimizeRequest request) {
        if (request.vacationAmount() > request.ptoDays()) {
            return ResponseEntity.badRequest().build();
        }

        List<VacationSuggestion> suggestions = optimizationService.optimize(
                request.country(), request.year(), request.ptoDays(), request.vacationAmount()
        );
        return ResponseEntity.ok(suggestions);
    }

    @GetMapping("/next-bridge")
    public ResponseEntity<BridgeSuggestion> nextBridge(@RequestParam @NotBlank String country) {
        return ResponseEntity.ok(bridgeService.findNextBridge(country));
    }
}
