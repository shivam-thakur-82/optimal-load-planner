package com.spring.smartLoadApp.controllers;

import com.spring.smartLoadApp.dto.request.OptimizationRequestDTO;
import com.spring.smartLoadApp.dto.response.OptimizationResponseDTO;
import com.spring.smartLoadApp.services.OptimizationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/load-optimizer")
public class LoadOptimizerController {

    // Spring injects the implementation automatically via the interface
    private final OptimizationService optimizationService;

    public LoadOptimizerController(OptimizationService optimizationService) {
        this.optimizationService = optimizationService;
    }

    @PostMapping("/optimize")
    public ResponseEntity<OptimizationResponseDTO> optimize(@Valid @RequestBody OptimizationRequestDTO request) {
        OptimizationResponseDTO response = optimizationService.optimize(request);
        return ResponseEntity.ok(response);
    }
}