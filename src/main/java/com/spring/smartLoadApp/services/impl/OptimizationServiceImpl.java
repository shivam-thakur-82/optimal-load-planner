package com.spring.smartLoadApp.services.impl;

import com.spring.smartLoadApp.dto.request.OptimizationRequestDTO;
import com.spring.smartLoadApp.dto.request.OrderRequestDTO;
import com.spring.smartLoadApp.dto.request.TruckRequestDTO;
import com.spring.smartLoadApp.dto.response.OptimizationResponseDTO;
import com.spring.smartLoadApp.exceptions.InvalidPayloadException;
import com.spring.smartLoadApp.exceptions.OptimizationFailureException;
import com.spring.smartLoadApp.models.Order;
import com.spring.smartLoadApp.models.Truck;
import com.spring.smartLoadApp.services.OptimizationService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OptimizationServiceImpl implements OptimizationService {

    @Override
    @Cacheable(value = "optimizations")
    public OptimizationResponseDTO optimize(OptimizationRequestDTO request) {
        try {
            Truck truck = mapToEntity(request.truck());
            List<Order> validOrders = request.orders().stream()
                    .map(this::mapToEntity)
                    .filter(o -> o.weightLbs() <= truck.maxWeightLbs() && o.volumeCuft() <= truck.maxVolumeCuft())
                    .toList();

            if (validOrders.isEmpty()) {
                return buildResponse(truck, Collections.emptyList(), 0, 0, 0);
            }

            Map<String, List<Order>> routeGroups = validOrders.stream()
                    .collect(Collectors.groupingBy(o -> o.origin() + "|" + o.destination() + "|" + o.isHazmat()));

            long bestGlobalPayout = -1;
            List<Order> bestGlobalCombo = Collections.emptyList();

            for (List<Order> group : routeGroups.values()) {
                List<Order> bestInGroup = findBestCombination(group, truck.maxWeightLbs(), truck.maxVolumeCuft());
                long groupPayout = bestInGroup.stream().mapToLong(Order::payoutCents).sum();

                if (groupPayout > bestGlobalPayout) {
                    bestGlobalPayout = groupPayout;
                    bestGlobalCombo = bestInGroup;
                }
            }

            long totalWeight = bestGlobalCombo.stream().mapToLong(Order::weightLbs).sum();
            long totalVolume = bestGlobalCombo.stream().mapToLong(Order::volumeCuft).sum();

            return buildResponse(truck, bestGlobalCombo, bestGlobalPayout, totalWeight, totalVolume);

        } catch (InvalidPayloadException e) {
            throw e;
        } catch (Exception e) {
            throw new OptimizationFailureException("Engine failed to process constraints: " + e.getMessage());
        }
    }

    private List<Order> findBestCombination(List<Order> orders, long maxWeight, long maxVolume) {
        int n = orders.size();
        if (n == 0) return Collections.emptyList();

        int totalStates = 1 << n;
        long[] weights = new long[totalStates];
        long[] volumes = new long[totalStates];
        long[] payouts = new long[totalStates];

        int bestMask = 0;
        long maxPayout = -1;

        for (int mask = 1; mask < totalStates; mask++) {
            int prevMask = mask & (mask - 1);
            int lowestBitIndex = Integer.numberOfTrailingZeros(mask);

            Order currentOrder = orders.get(lowestBitIndex);

            weights[mask] = weights[prevMask] + currentOrder.weightLbs();
            volumes[mask] = volumes[prevMask] + currentOrder.volumeCuft();
            payouts[mask] = payouts[prevMask] + currentOrder.payoutCents();

            if (weights[mask] <= maxWeight && volumes[mask] <= maxVolume) {
                if (payouts[mask] > maxPayout) {
                    maxPayout = payouts[mask];
                    bestMask = mask;
                } else if (payouts[mask] == maxPayout) {
                    long currentUtil = weights[mask] + volumes[mask];
                    long bestUtil = weights[bestMask] + volumes[bestMask];
                    if (currentUtil > bestUtil) {
                        bestMask = mask;
                    }
                }
            }
        }

        List<Order> result = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if ((bestMask & (1 << i)) != 0) {
                result.add(orders.get(i));
            }
        }
        return result;
    }

    // --- Mappers & Builders ---

    private Truck mapToEntity(TruckRequestDTO dto) {
        return new Truck(dto.id(), dto.maxWeightLbs(), dto.maxVolumeCuft());
    }

    private Order mapToEntity(OrderRequestDTO dto) {
        // 1. Cross-Field Business Validation (Fail Fast)
        if (dto.pickupDate() != null && dto.deliveryDate() != null) {
            try {
                LocalDate pickup = LocalDate.parse(dto.pickupDate());
                LocalDate delivery = LocalDate.parse(dto.deliveryDate());

                if (pickup.isAfter(delivery)) {
                    throw new InvalidPayloadException("Pickup date cannot be after delivery date for order: " + dto.id());
                }
            } catch (DateTimeParseException e) {
                throw new InvalidPayloadException("Invalid date format for order: " + dto.id() + ". Expected YYYY-MM-DD.");
            }
        }

        // 2. Map to Domain Object
        return new Order(dto.id(), dto.payoutCents(), dto.weightLbs(), dto.volumeCuft(),
                dto.origin(), dto.destination(), dto.pickupDate(), dto.deliveryDate(), dto.isHazmat());
    }

    private OptimizationResponseDTO buildResponse(Truck truck, List<Order> selectedOrders, long payout, long weight, long volume) {
        List<String> ids = selectedOrders.stream().map(Order::id).toList();

        double weightUtil = truck.maxWeightLbs() > 0 ? (double) weight / truck.maxWeightLbs() * 100.0 : 0;
        double volumeUtil = truck.maxVolumeCuft() > 0 ? (double) volume / truck.maxVolumeCuft() * 100.0 : 0;

        weightUtil = Math.round(weightUtil * 100.0) / 100.0;
        volumeUtil = Math.round(volumeUtil * 100.0) / 100.0;

        return new OptimizationResponseDTO(truck.id(), ids, payout, weight, volume, weightUtil, volumeUtil);
    }
}
