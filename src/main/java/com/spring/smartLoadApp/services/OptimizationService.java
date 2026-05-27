package com.spring.smartLoadApp.services;

import com.spring.smartLoadApp.dto.request.OptimizationRequestDTO;
import com.spring.smartLoadApp.dto.response.OptimizationResponseDTO;

public interface OptimizationService {
    OptimizationResponseDTO optimize(OptimizationRequestDTO request);
}
