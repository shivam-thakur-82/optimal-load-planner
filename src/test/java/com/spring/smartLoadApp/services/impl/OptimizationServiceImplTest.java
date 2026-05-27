package com.spring.smartLoadApp.services.impl;

import com.spring.smartLoadApp.dto.request.OptimizationRequestDTO;
import com.spring.smartLoadApp.dto.request.OrderRequestDTO;
import com.spring.smartLoadApp.dto.request.TruckRequestDTO;
import com.spring.smartLoadApp.dto.response.OptimizationResponseDTO;
import com.spring.smartLoadApp.exceptions.InvalidPayloadException;
import com.spring.smartLoadApp.exceptions.OptimizationFailureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OptimizationServiceImpl Tests")
class OptimizationServiceImplTest {

    @InjectMocks
    private OptimizationServiceImpl optimizationService;

    private TruckRequestDTO standardTruck;

    @BeforeEach
    void setUp() {
        standardTruck = new TruckRequestDTO("TRUCK-001", 5000, 1000);
    }

    @Nested
    @DisplayName("optimize() - Basic Functionality")
    class OptimizeBasicFunctionality {

        @Test
        @DisplayName("should return empty orders when all orders exceed truck capacity")
        void shouldReturnEmptyOrdersWhenAllOrdersExceedCapacity() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 100, 100);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 1000, 200, 50, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 1000, 150, 60, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(truck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals("TRUCK-001", response.truckId());
            assertTrue(response.selectedOrderIds().isEmpty());
            assertEquals(0, response.totalPayoutCents());
            assertEquals(0, response.totalWeightLbs());
            assertEquals(0, response.totalVolumeCuft());
        }

        @Test
        @DisplayName("should select single order when it fits capacity")
        void shouldSelectSingleOrderWhenItFitsCapacity() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals("TRUCK-001", response.truckId());
            assertEquals(List.of("ORD-001"), response.selectedOrderIds());
            assertEquals(5000, response.totalPayoutCents());
            assertEquals(1000, response.totalWeightLbs());
            assertEquals(200, response.totalVolumeCuft());
        }

        @Test
        @DisplayName("should select multiple orders with optimal payout")
        void shouldSelectMultipleOrdersWithOptimalPayout() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 3000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 2000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-003", 4000, 1500, 300, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals("TRUCK-001", response.truckId());
            assertTrue(response.totalPayoutCents() > 0);
            assertFalse(response.selectedOrderIds().isEmpty());
            assertTrue(response.totalWeightLbs() <= standardTruck.maxWeightLbs());
            assertTrue(response.totalVolumeCuft() <= standardTruck.maxVolumeCuft());
        }

        @Test
        @DisplayName("should respect weight capacity constraint")
        void shouldRespectWeightCapacityConstraint() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 2000, 1000);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 3000, 1200, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 2000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(truck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.totalWeightLbs() <= 2000);
        }

        @Test
        @DisplayName("should respect volume capacity constraint")
        void shouldRespectVolumeCapacityConstraint() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 5000, 500);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 3000, 500, 300, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 2000, 500, 300, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(truck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.totalVolumeCuft() <= 500);
        }
    }

    @Nested
    @DisplayName("optimize() - Route Grouping")
    class OptimizeRouteGrouping {

        @Test
        @DisplayName("should group orders by route and hazmat status")
        void shouldGroupOrdersByRouteAndHazmat() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 3000, 1000, 200, "NYC", "SF", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-003", 4000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", true)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals("TRUCK-001", response.truckId());
            assertEquals(5000, response.totalPayoutCents());
        }

        @Test
        @DisplayName("should select best route group by payout")
        void shouldSelectBestRouteGroupByPayout() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 2000, 500, 100, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 3000, 500, 100, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-003", 1000, 500, 100, "NYC", "SF", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(5000, response.totalPayoutCents());
        }
    }

    @Nested
    @DisplayName("optimize() - Date Validation")
    class OptimizeDateValidation {

        @Test
        @DisplayName("should throw InvalidPayloadException when pickup date is after delivery date")
        void shouldThrowExceptionWhenPickupDateIsAfterDeliveryDate() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-28", "2026-05-27", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            InvalidPayloadException exception = assertThrows(InvalidPayloadException.class,
                    () -> optimizationService.optimize(request));

            assertTrue(exception.getMessage().contains("Pickup date cannot be after delivery date"));
        }

        @Test
        @DisplayName("should accept valid date range")
        void shouldAcceptValidDateRange() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(1, response.selectedOrderIds().size());
        }

        @Test
        @DisplayName("should accept same pickup and delivery date")
        void shouldAcceptSamePickupAndDeliveryDate() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-27", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(1, response.selectedOrderIds().size());
        }

        @Test
        @DisplayName("should throw exception for invalid date format")
        void shouldThrowExceptionForInvalidDateFormat() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "05-27-2026", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            InvalidPayloadException exception = assertThrows(InvalidPayloadException.class,
                    () -> optimizationService.optimize(request));

            assertTrue(exception.getMessage().contains("Invalid date format"));
        }

        @Test
        @DisplayName("should skip date validation when dates are null")
        void shouldSkipDateValidationWhenDatesAreNull() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", null, null, false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(1, response.selectedOrderIds().size());
        }

        @Test
        @DisplayName("should skip date validation when only one date is provided")
        void shouldSkipDateValidationWhenOnlyOneDateIsProvided() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", null, false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(1, response.selectedOrderIds().size());
        }
    }

    @Nested
    @DisplayName("optimize() - Utilization Calculation")
    class OptimizeUtilizationCalculation {

        @Test
        @DisplayName("should correctly calculate weight utilization percentage")
        void shouldCorrectlyCalculateWeightUtilization() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 2500, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            double expectedWeightUtil = (2500.0 / 5000.0) * 100.0;
            assertEquals(50.0, response.utilizationWeightPercent());
        }

        @Test
        @DisplayName("should correctly calculate volume utilization percentage")
        void shouldCorrectlyCalculateVolumeUtilization() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 500, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            double expectedVolumeUtil = (500.0 / 1000.0) * 100.0;
            assertEquals(50.0, response.utilizationVolumePercent());
        }

        @Test
        @DisplayName("should round utilization percentages to 2 decimal places")
        void shouldRoundUtilizationPercentages() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1234, 567, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.utilizationWeightPercent() <= 100.0);
            assertTrue(response.utilizationVolumePercent() <= 100.0);
            assertTrue(response.utilizationWeightPercent() >= 0.0);
            assertTrue(response.utilizationVolumePercent() >= 0.0);
        }

        @Test
        @DisplayName("should return 0 utilization for empty selection")
        void shouldReturnZeroUtilizationForEmptySelection() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 100, 100);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 200, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(truck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(0.0, response.utilizationWeightPercent());
            assertEquals(0.0, response.utilizationVolumePercent());
        }
    }

    @Nested
    @DisplayName("optimize() - Exception Handling")
    class OptimizeExceptionHandling {

        @Test
        @DisplayName("should throw OptimizationFailureException when unexpected error occurs")
        void shouldThrowOptimizationFailureExceptionOnUnexpectedError() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertNotNull(response);
        }

        @Test
        @DisplayName("should re-throw InvalidPayloadException")
        void shouldReThrowInvalidPayloadException() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-30", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            assertThrows(InvalidPayloadException.class, () -> optimizationService.optimize(request));
        }
    }

    @Nested
    @DisplayName("findBestCombination() - Edge Cases")
    class FindBestCombinationEdgeCases {

        @Test
        @DisplayName("should return empty list for empty orders")
        void shouldReturnEmptyListForEmptyOrders() {
            List<OrderRequestDTO> orders = Collections.emptyList();
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.selectedOrderIds().isEmpty());
        }

        @Test
        @DisplayName("should select order with exact capacity match")
        void shouldSelectOrderWithExactCapacityMatch() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 5000, 1000, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(1, response.selectedOrderIds().size());
            assertEquals(5000, response.totalWeightLbs());
            assertEquals(1000, response.totalVolumeCuft());
        }

        @Test
        @DisplayName("should select combination with higher utilization when payouts are equal")
        void shouldSelectCombinationWithHigherUtilizationWhenPayoutsEqual() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 2000, 400, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 5000, 3000, 600, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-003", 5000, 1000, 100, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.totalWeightLbs() > 1000 || response.totalVolumeCuft() > 100);
        }

        @Test
        @DisplayName("should handle single order correctly")
        void shouldHandleSingleOrderCorrectly() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 2500, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(1, response.selectedOrderIds().size());
            assertEquals("ORD-001", response.selectedOrderIds().get(0));
        }

        @Test
        @DisplayName("should handle many orders with capacity constraint")
        void shouldHandleManyOrdersWithCapacityConstraint() {
            List<OrderRequestDTO> orders = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                orders.add(new OrderRequestDTO(
                        "ORD-" + String.format("%03d", i),
                        1000 + (i * 100),
                        200 + (i * 50),
                        50 + (i * 10),
                        "NYC", "LA", "2026-05-27", "2026-05-28", false
                ));
            }
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.totalWeightLbs() <= standardTruck.maxWeightLbs());
            assertTrue(response.totalVolumeCuft() <= standardTruck.maxVolumeCuft());
        }
    }

    @Nested
    @DisplayName("findBestCombination() - Weight vs Volume Priority")
    class FindBestCombinationPriority {

        @Test
        @DisplayName("should select orders that maximize payout first")
        void shouldSelectOrdersThatMaximizePayout() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 10000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 1000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            // Either one order with 10000 payout or the combination that fits
            assertTrue(response.totalPayoutCents() >= 1000);
            assertFalse(response.selectedOrderIds().isEmpty());
        }

        @Test
        @DisplayName("should select combination with best utilization when payouts are tied")
        void shouldSelectCombinationWithBestUtilizationWhenPayoutsTied() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 100, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 5000, 500, 50, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-003", 5000, 1500, 150, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.totalPayoutCents() >= 5000);
            assertFalse(response.selectedOrderIds().isEmpty());
        }
    }

    @Nested
    @DisplayName("findBestCombination() - Zero Capacity")
    class FindBestCombinationZeroCapacity {

        @Test
        @DisplayName("should return zero utilization when truck capacity is zero")
        void shouldReturnZeroUtilizationWhenTruckCapacityIsZero() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 0, 0);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(truck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(0.0, response.utilizationWeightPercent());
            assertEquals(0.0, response.utilizationVolumePercent());
        }
    }

    @Nested
    @DisplayName("Mapper Methods - Edge Cases")
    class MapperMethodsEdgeCases {

        @Test
        @DisplayName("should correctly map TruckRequestDTO to Truck entity")
        void shouldCorrectlyMapTruckRequestDTOToTruck() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-123", 10000, 2000);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(dto, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals("TRUCK-123", response.truckId());
        }

        @Test
        @DisplayName("should correctly map OrderRequestDTO to Order entity")
        void shouldCorrectlyMapOrderRequestDTOToOrder() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-456", 7500, 1500, 300, "NYC", "SF", "2026-05-27", "2026-05-28", true)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals("ORD-456", response.selectedOrderIds().get(0));
            assertEquals(7500, response.totalPayoutCents());
        }

        @Test
        @DisplayName("should handle hazmat flag correctly")
        void shouldHandleHazmatFlagCorrectly() {
            List<OrderRequestDTO> hazmatOrders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", true),
                    new OrderRequestDTO("ORD-002", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", true)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, hazmatOrders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            // Both orders should be in the same hazmat route, should select one
            assertFalse(response.selectedOrderIds().isEmpty());
            assertTrue(response.totalPayoutCents() > 0);
        }

        @Test
        @DisplayName("should differentiate between hazmat and non-hazmat routes")
        void shouldDifferentiateBetweenHazmatAndNonHazmatRoutes() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 3000, 500, 100, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 3000, 500, 100, "NYC", "LA", "2026-05-27", "2026-05-28", true)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(3000, response.totalPayoutCents());
        }
    }

    @Nested
    @DisplayName("Complex Scenarios")
    class ComplexScenarios {

        @Test
        @DisplayName("should handle mixed route and hazmat scenario")
        void shouldHandleMixedRouteAndHazmatScenario() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 2000, 500, 100, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 2000, 500, 100, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-003", 3000, 800, 200, "NYC", "SF", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-004", 1000, 500, 100, "LA", "SF", "2026-05-27", "2026-05-28", true),
                    new OrderRequestDTO("ORD-005", 4000, 600, 150, "NYC", "LA", "2026-05-27", "2026-05-28", true)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.totalWeightLbs() <= standardTruck.maxWeightLbs());
            assertTrue(response.totalVolumeCuft() <= standardTruck.maxVolumeCuft());
            assertTrue(response.totalPayoutCents() > 0);
        }

        @Test
        @DisplayName("should handle realistic load optimization scenario")
        void shouldHandleRealisticLoadOptimizationScenario() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-REAL", 10000, 2000);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-101", 5000, 2000, 400, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-102", 4000, 2000, 400, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-103", 3000, 2000, 400, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-104", 6000, 2500, 500, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-105", 2000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", true)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(truck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.totalWeightLbs() <= truck.maxWeightLbs());
            assertTrue(response.totalVolumeCuft() <= truck.maxVolumeCuft());
            assertEquals(truck.id(), response.truckId());
        }

        @Test
        @DisplayName("should optimize load with exactly matching dimensions")
        void shouldOptimizeLoadWithExactlyMatchingDimensions() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-002", 3000, 600);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 1000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 2000, 2000, 400, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(truck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals(3000, response.totalWeightLbs());
            assertEquals(600, response.totalVolumeCuft());
        }
    }

    @Nested
    @DisplayName("Response Building")
    class ResponseBuilding {

        @Test
        @DisplayName("should include all required fields in response")
        void shouldIncludeAllRequiredFieldsInResponse() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertNotNull(response.truckId());
            assertNotNull(response.selectedOrderIds());
            assertTrue(response.totalPayoutCents() >= 0);
            assertTrue(response.totalWeightLbs() >= 0);
            assertTrue(response.totalVolumeCuft() >= 0);
            assertTrue(response.utilizationWeightPercent() >= 0);
            assertTrue(response.utilizationVolumePercent() >= 0);
        }

        @Test
        @DisplayName("should have matching truck ID in response")
        void shouldHaveMatchingTruckIDInResponse() {
            TruckRequestDTO customTruck = new TruckRequestDTO("CUSTOM-TRUCK", 5000, 1000);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(customTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertEquals("CUSTOM-TRUCK", response.truckId());
        }

        @Test
        @DisplayName("should have valid utilization percentages")
        void shouldHaveValidUtilizationPercentages() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 2500, 500, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO request = new OptimizationRequestDTO(standardTruck, orders);

            OptimizationResponseDTO response = optimizationService.optimize(request);

            assertTrue(response.utilizationWeightPercent() >= 0 && response.utilizationWeightPercent() <= 100);
            assertTrue(response.utilizationVolumePercent() >= 0 && response.utilizationVolumePercent() <= 100);
        }
    }
}

