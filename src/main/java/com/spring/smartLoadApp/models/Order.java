package com.spring.smartLoadApp.models;

public record Order(
        String id,
        long payoutCents,
        long weightLbs,
        long volumeCuft,
        String origin,
        String destination,
        String pickupDate,
        String deliveryDate,
        boolean isHazmat
) {}
