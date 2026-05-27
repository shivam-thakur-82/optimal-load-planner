package com.spring.smartLoadApp.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record TruckRequestDTO (
    @NotBlank(message = "Truck ID is required")
    @JsonProperty("id") String id,

    @Min(value = 1, message = "Max weight must be greater than 0")
    @JsonProperty("max_weight_lbs") long maxWeightLbs,

    @Min(value = 1, message = "Max volume must be greater than 0")
    @JsonProperty("max_volume_cuft") long maxVolumeCuft
) {}
