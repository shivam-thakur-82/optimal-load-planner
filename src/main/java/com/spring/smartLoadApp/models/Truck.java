package com.spring.smartLoadApp.models;

public record Truck(
        String id,
        long maxWeightLbs,
        long maxVolumeCuft
) {}