package com.spring.smartLoadApp.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record OrderRequestDTO (

    @NotBlank
    @JsonProperty("id") String id,
    @JsonProperty("payout_cents") long payoutCents,
    @JsonProperty("weight_lbs") long weightLbs,
    @JsonProperty("volume_cuft") long volumeCuft,
    @NotBlank @JsonProperty("origin") String origin,
    @NotBlank @JsonProperty("destination") String destination,
    @JsonProperty("pickup_date") String pickupDate,
    @JsonProperty("delivery_date") String deliveryDate,
    @JsonProperty("is_hazmat") boolean isHazmat
) {}
