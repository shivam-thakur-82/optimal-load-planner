package com.spring.smartLoadApp.dto.response;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OptimizationResponseDTO Tests")
class OptimizationResponseDTOTest {

    @Nested
    @DisplayName("OptimizationResponseDTO Creation")
    class OptimizationResponseDTOCreation {

        @Test
        @DisplayName("should create OptimizationResponseDTO with all parameters")
        void shouldCreateOptimizationResponseDTOWithAllParameters() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001", "ORD-002"),
                    10000,
                    2000,
                    400,
                    40.0,
                    40.0
            );

            assertNotNull(dto);
            assertEquals("TRUCK-001", dto.truckId());
            assertEquals(List.of("ORD-001", "ORD-002"), dto.selectedOrderIds());
            assertEquals(10000, dto.totalPayoutCents());
            assertEquals(2000, dto.totalWeightLbs());
            assertEquals(400, dto.totalVolumeCuft());
            assertEquals(40.0, dto.utilizationWeightPercent());
            assertEquals(40.0, dto.utilizationVolumePercent());
        }

        @Test
        @DisplayName("should create OptimizationResponseDTO with single order")
        void shouldCreateOptimizationResponseDTOWithSingleOrder() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );

            assertEquals(1, dto.selectedOrderIds().size());
            assertEquals("ORD-001", dto.selectedOrderIds().get(0));
        }

        @Test
        @DisplayName("should create OptimizationResponseDTO with empty order list")
        void shouldCreateOptimizationResponseDTOWithEmptyOrderList() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of(),
                    0,
                    0,
                    0,
                    0.0,
                    0.0
            );

            assertTrue(dto.selectedOrderIds().isEmpty());
            assertEquals(0, dto.totalPayoutCents());
        }

        @Test
        @DisplayName("should create OptimizationResponseDTO with zero utilization")
        void shouldCreateOptimizationResponseDTOWithZeroUtilization() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of(),
                    0,
                    0,
                    0,
                    0.0,
                    0.0
            );

            assertEquals(0.0, dto.utilizationWeightPercent());
            assertEquals(0.0, dto.utilizationVolumePercent());
        }

        @Test
        @DisplayName("should create OptimizationResponseDTO with 100% utilization")
        void shouldCreateOptimizationResponseDTOWith100PercentUtilization() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    5000,
                    1000,
                    100.0,
                    100.0
            );

            assertEquals(100.0, dto.utilizationWeightPercent());
            assertEquals(100.0, dto.utilizationVolumePercent());
        }

        @Test
        @DisplayName("should create OptimizationResponseDTO with large values")
        void shouldCreateOptimizationResponseDTOWithLargeValues() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-LARGE",
                    List.of("ORD-001", "ORD-002", "ORD-003"),
                    Long.MAX_VALUE,
                    Long.MAX_VALUE,
                    Long.MAX_VALUE,
                    99.99,
                    99.99
            );

            assertEquals(Long.MAX_VALUE, dto.totalPayoutCents());
            assertEquals(Long.MAX_VALUE, dto.totalWeightLbs());
            assertEquals(Long.MAX_VALUE, dto.totalVolumeCuft());
        }

        @Test
        @DisplayName("should create OptimizationResponseDTO with decimal utilization")
        void shouldCreateOptimizationResponseDTOWithDecimalUtilization() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1234,
                    567,
                    24.68,
                    56.7
            );

            assertEquals(24.68, dto.utilizationWeightPercent());
            assertEquals(56.7, dto.utilizationVolumePercent());
        }
    }

    @Nested
    @DisplayName("OptimizationResponseDTO Accessors")
    class OptimizationResponseDTOAccessors {

        private OptimizationResponseDTO dto;

        @BeforeEach
        void setUp() {
            dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001", "ORD-002"),
                    10000,
                    2000,
                    400,
                    40.0,
                    40.0
            );
        }

        @Test
        @DisplayName("should return correct truck ID")
        void shouldReturnCorrectTruckID() {
            assertEquals("TRUCK-001", dto.truckId());
        }

        @Test
        @DisplayName("should return correct selected order IDs")
        void shouldReturnCorrectSelectedOrderIDs() {
            List<String> ids = dto.selectedOrderIds();
            assertEquals(2, ids.size());
            assertTrue(ids.contains("ORD-001"));
            assertEquals("ORD-001", ids.getFirst());
        }

        @Test
        @DisplayName("should return correct total payout cents")
        void shouldReturnCorrectTotalPayoutCents() {
            assertEquals(10000, dto.totalPayoutCents());
        }

        @Test
        @DisplayName("should return correct total weight pounds")
        void shouldReturnCorrectTotalWeightPounds() {
            assertEquals(2000, dto.totalWeightLbs());
        }

        @Test
        @DisplayName("should return correct total volume cubic feet")
        void shouldReturnCorrectTotalVolumeCubicFeet() {
            assertEquals(400, dto.totalVolumeCuft());
        }

        @Test
        @DisplayName("should return correct weight utilization percent")
        void shouldReturnCorrectWeightUtilizationPercent() {
            assertEquals(40.0, dto.utilizationWeightPercent());
        }

        @Test
        @DisplayName("should return correct volume utilization percent")
        void shouldReturnCorrectVolumeUtilizationPercent() {
            assertEquals(40.0, dto.utilizationVolumePercent());
        }
    }

    @Nested
    @DisplayName("OptimizationResponseDTO Equality")
    class OptimizationResponseDTOEquality {

        @Test
        @DisplayName("should be equal to another DTO with same values")
        void shouldBeEqualToAnotherDTOWithSameValues() {
            OptimizationResponseDTO dto1 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            OptimizationResponseDTO dto2 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );

            assertEquals(dto1, dto2);
        }

        @Test
        @DisplayName("should not be equal to DTO with different truck ID")
        void shouldNotBeEqualToDTOWithDifferentTruckID() {
            OptimizationResponseDTO dto1 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            OptimizationResponseDTO dto2 = new OptimizationResponseDTO(
                    "TRUCK-002",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );

            assertNotEquals(dto1, dto2);
        }

        @Test
        @DisplayName("should not be equal to DTO with different orders")
        void shouldNotBeEqualToDTOWithDifferentOrders() {
            OptimizationResponseDTO dto1 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            OptimizationResponseDTO dto2 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-002"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );

            assertNotEquals(dto1, dto2);
        }

        @Test
        @DisplayName("should not be equal to DTO with different payout")
        void shouldNotBeEqualToDTOWithDifferentPayout() {
            OptimizationResponseDTO dto1 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            OptimizationResponseDTO dto2 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    6000,
                    1000,
                    200,
                    20.0,
                    20.0
            );

            assertNotEquals(dto1, dto2);
        }

        @Test
        @DisplayName("should not be equal to DTO with different weight")
        void shouldNotBeEqualToDTOWithDifferentWeight() {
            OptimizationResponseDTO dto1 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            OptimizationResponseDTO dto2 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    2000,
                    200,
                    20.0,
                    20.0
            );

            assertNotEquals(dto1, dto2);
        }

        @Test
        @DisplayName("should not be equal to DTO with different volume")
        void shouldNotBeEqualToDTOWithDifferentVolume() {
            OptimizationResponseDTO dto1 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            OptimizationResponseDTO dto2 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    300,
                    20.0,
                    20.0
            );

            assertNotEquals(dto1, dto2);
        }

        @Test
        @DisplayName("should not be equal to DTO with different utilization")
        void shouldNotBeEqualToDTOWithDifferentUtilization() {
            OptimizationResponseDTO dto1 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            OptimizationResponseDTO dto2 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    30.0,
                    30.0
            );

            assertNotEquals(dto1, dto2);
        }
    }

    @Nested
    @DisplayName("OptimizationResponseDTO Hash Code")
    class OptimizationResponseDTOHashCode {

        @Test
        @DisplayName("should have same hash code for equal DTOs")
        void shouldHaveSameHashCodeForEqualDTOs() {
            OptimizationResponseDTO dto1 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            OptimizationResponseDTO dto2 = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );

            assertEquals(dto1.hashCode(), dto2.hashCode());
        }

        @Test
        @DisplayName("should work in collections")
        void shouldWorkInCollections() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            var set = new java.util.HashSet<>();
            set.add(dto);

            assertTrue(set.contains(dto));
        }
    }

    @Nested
    @DisplayName("OptimizationResponseDTO String Representation")
    class OptimizationResponseDTOStringRepresentation {

        @Test
        @DisplayName("should have meaningful toString()")
        void shouldHaveMeaningfulToString() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    1000,
                    200,
                    20.0,
                    20.0
            );
            String toString = dto.toString();

            assertNotNull(toString);
            assertTrue(toString.contains("TRUCK-001") || toString.contains("OptimizationResponseDTO"));
        }
    }

    @Nested
    @DisplayName("OptimizationResponseDTO Realistic Scenarios")
    class OptimizationResponseDTORealisticScenarios {

        @Test
        @DisplayName("should handle full truck scenario")
        void shouldHandleFullTruckScenario() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-FREIGHT-001",
                    List.of("ORD-100", "ORD-101", "ORD-102", "ORD-103", "ORD-104"),
                    50000,
                    10000,
                    2500,
                    100.0,
                    100.0
            );

            assertEquals("TRUCK-FREIGHT-001", dto.truckId());
            assertEquals(5, dto.selectedOrderIds().size());
            assertEquals(100.0, dto.utilizationWeightPercent());
            assertEquals(100.0, dto.utilizationVolumePercent());
        }

        @Test
        @DisplayName("should handle partial load scenario")
        void shouldHandlePartialLoadScenario() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001", "ORD-002"),
                    15000,
                    3500,
                    700,
                    35.0,
                    35.0
            );

            assertTrue(dto.utilizationWeightPercent() < 100.0);
            assertTrue(dto.utilizationVolumePercent() < 100.0);
        }

        @Test
        @DisplayName("should handle empty truck scenario")
        void shouldHandleEmptyTruckScenario() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of(),
                    0,
                    0,
                    0,
                    0.0,
                    0.0
            );

            assertTrue(dto.selectedOrderIds().isEmpty());
            assertEquals(0.0, dto.utilizationWeightPercent());
            assertEquals(0.0, dto.utilizationVolumePercent());
        }
    }

    @Nested
    @DisplayName("OptimizationResponseDTO Edge Cases")
    class OptimizationResponseDTOEdgeCases {

        @Test
        @DisplayName("should handle very high payout")
        void shouldHandleVeryHighPayout() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    999999999999L,
                    1000,
                    200,
                    20.0,
                    20.0
            );

            assertEquals(999999999999L, dto.totalPayoutCents());
        }

        @Test
        @DisplayName("should handle many selected orders")
        void shouldHandleManySelectedOrders() {
            List<String> orderIds = new java.util.ArrayList<>();
            for (int i = 0; i < 100; i++) {
                orderIds.add("ORD-" + String.format("%03d", i));
            }
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    orderIds,
                    100000,
                    5000,
                    1000,
                    50.0,
                    50.0
            );

            assertEquals(100, dto.selectedOrderIds().size());
        }

        @Test
        @DisplayName("should handle partial utilization")
        void shouldHandlePartialUtilization() {
            OptimizationResponseDTO dto = new OptimizationResponseDTO(
                    "TRUCK-001",
                    List.of("ORD-001"),
                    5000,
                    2345,
                    678,
                    46.9,
                    67.8
            );

            assertTrue(dto.utilizationWeightPercent() > 0 && dto.utilizationWeightPercent() < 100);
            assertTrue(dto.utilizationVolumePercent() > 0 && dto.utilizationVolumePercent() < 100);
        }
    }
}

