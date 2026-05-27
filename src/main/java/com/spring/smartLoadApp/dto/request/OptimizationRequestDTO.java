package com.spring.smartLoadApp.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record OptimizationRequestDTO (
        @Valid @NotNull(message = "Truck details are required") TruckRequestDTO truck,
        @Valid @NotEmpty(message = "At least one order must be provided") List<OrderRequestDTO> orders
) {}
