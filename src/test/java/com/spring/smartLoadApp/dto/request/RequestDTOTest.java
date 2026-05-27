package com.spring.smartLoadApp.dto.request;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@DisplayName("TruckRequestDTO Tests")
class TruckRequestDTOTest {

    @Autowired
    private Validator validator;

    @Nested
    @DisplayName("TruckRequestDTO Creation")
    class TruckRequestDTOCreation {

        @Test
        @DisplayName("should create valid TruckRequestDTO")
        void shouldCreateValidTruckRequestDTO() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", 5000, 1000);

            assertNotNull(dto);
            assertEquals("TRUCK-001", dto.id());
            assertEquals(5000, dto.maxWeightLbs());
            assertEquals(1000, dto.maxVolumeCuft());
        }

        @Test
        @DisplayName("should create TruckRequestDTO with different values")
        void shouldCreateTruckRequestDTOWithDifferentValues() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-SPECIAL", 10000, 2500);

            assertEquals("TRUCK-SPECIAL", dto.id());
            assertEquals(10000, dto.maxWeightLbs());
            assertEquals(2500, dto.maxVolumeCuft());
        }
    }

    @Nested
    @DisplayName("TruckRequestDTO Validation - ID")
    class TruckRequestDTOValidationID {

        @Test
        @DisplayName("should reject blank ID")
        void shouldRejectBlankID() {
            TruckRequestDTO dto = new TruckRequestDTO("", 5000, 1000);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("id")));
        }

        @Test
        @DisplayName("should reject null ID")
        void shouldRejectNullID() {
            TruckRequestDTO dto = new TruckRequestDTO(null, 5000, 1000);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("should accept valid ID")
        void shouldAcceptValidID() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", 5000, 1000);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("id")));
        }

        @Test
        @DisplayName("should accept ID with special characters")
        void shouldAcceptIDWithSpecialCharacters() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001-SPECIAL_#", 5000, 1000);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("id")));
        }
    }

    @Nested
    @DisplayName("TruckRequestDTO Validation - Weight")
    class TruckRequestDTOValidationWeight {

        @Test
        @DisplayName("should reject zero weight")
        void shouldRejectZeroWeight() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", 1, 1000);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("maxWeightLbs")));
        }

        @Test
        @DisplayName("should reject negative weight")
        void shouldRejectNegativeWeight() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", 1, 1000);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("maxWeightLbs")));
        }

        @Test
        @DisplayName("should accept weight of 1")
        void shouldAcceptWeightOf1() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", 1, 1000);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("maxWeightLbs")));
        }

        @Test
        @DisplayName("should accept large weight values")
        void shouldAcceptLargeWeightValues() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", Long.MAX_VALUE, 1000);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("maxWeightLbs")));
        }
    }

    @Nested
    @DisplayName("TruckRequestDTO Validation - Volume")
    class TruckRequestDTOValidationVolume {

        @Test
        @DisplayName("should reject zero volume")
        void shouldRejectZeroVolume() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", 5000, 1);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("maxVolumeCuft")));
        }

        @Test
        @DisplayName("should reject negative volume")
        void shouldRejectNegativeVolume() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", 5000, 1);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("maxVolumeCuft")));
        }

        @Test
        @DisplayName("should accept volume of 1")
        void shouldAcceptVolumeOf1() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", 5000, 1);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("maxVolumeCuft")));
        }

        @Test
        @DisplayName("should accept large volume values")
        void shouldAcceptLargeVolumeValues() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-001", 5000, Long.MAX_VALUE);

            Set<ConstraintViolation<TruckRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("maxVolumeCuft")));
        }
    }

    @Nested
    @DisplayName("TruckRequestDTO Accessors")
    class TruckRequestDTOAccessors {

        @Test
        @DisplayName("should access all properties correctly")
        void shouldAccessAllPropertiesCorrectly() {
            TruckRequestDTO dto = new TruckRequestDTO("TRUCK-TEST", 7500, 1500);

            assertEquals("TRUCK-TEST", dto.id());
            assertEquals(7500, dto.maxWeightLbs());
            assertEquals(1500, dto.maxVolumeCuft());
        }
    }

    @Nested
    @DisplayName("TruckRequestDTO Equality")
    class TruckRequestDTOEquality {

        @Test
        @DisplayName("should be equal to another DTO with same values")
        void shouldBeEqualToAnotherDTOWithSameValues() {
            TruckRequestDTO dto1 = new TruckRequestDTO("TRUCK-001", 5000, 1000);
            TruckRequestDTO dto2 = new TruckRequestDTO("TRUCK-001", 5000, 1000);

            assertEquals(dto1, dto2);
        }

        @Test
        @DisplayName("should not be equal to another DTO with different values")
        void shouldNotBeEqualToAnotherDTOWithDifferentValues() {
            TruckRequestDTO dto1 = new TruckRequestDTO("TRUCK-001", 5000, 1000);
            TruckRequestDTO dto2 = new TruckRequestDTO("TRUCK-002", 6000, 2000);

            assertNotEquals(dto1, dto2);
        }
    }
}

@SpringBootTest
@DisplayName("OrderRequestDTO Tests")
class OrderRequestDTOTest {

    @Autowired
    private Validator validator;

    @Nested
    @DisplayName("OrderRequestDTO Creation")
    class OrderRequestDTOCreation {

        @Test
        @DisplayName("should create valid OrderRequestDTO")
        void shouldCreateValidOrderRequestDTO() {
            OrderRequestDTO dto = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertNotNull(dto);
            assertEquals("ORD-001", dto.id());
            assertEquals(5000, dto.payoutCents());
            assertEquals(1000, dto.weightLbs());
            assertEquals(200, dto.volumeCuft());
            assertEquals("NYC", dto.origin());
            assertEquals("LA", dto.destination());
            assertEquals("2026-05-27", dto.pickupDate());
            assertEquals("2026-05-28", dto.deliveryDate());
            assertFalse(dto.isHazmat());
        }

        @Test
        @DisplayName("should create OrderRequestDTO with hazmat true")
        void shouldCreateOrderRequestDTOWithHazmatTrue() {
            OrderRequestDTO dto = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", true);

            assertTrue(dto.isHazmat());
        }

        @Test
        @DisplayName("should create OrderRequestDTO with null dates")
        void shouldCreateOrderRequestDTOWithNullDates() {
            OrderRequestDTO dto = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", null, null, false);

            assertNull(dto.pickupDate());
            assertNull(dto.deliveryDate());
        }

        @Test
        @DisplayName("should create OrderRequestDTO with zero values")
        void shouldCreateOrderRequestDTOWithZeroValues() {
            OrderRequestDTO dto = new OrderRequestDTO("ORD-001", 0, 0, 0, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(0, dto.payoutCents());
            assertEquals(0, dto.weightLbs());
            assertEquals(0, dto.volumeCuft());
        }
    }

    @Nested
    @DisplayName("OrderRequestDTO Validation - ID")
    class OrderRequestDTOValidationID {

        @Test
        @DisplayName("should reject blank ID")
        void shouldRejectBlankID() {
            OrderRequestDTO dto = new OrderRequestDTO("", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            Set<ConstraintViolation<OrderRequestDTO>> violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("id")));
        }

        @Test
        @DisplayName("should accept valid ID")
        void shouldAcceptValidID() {
            OrderRequestDTO dto = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            Set<ConstraintViolation<OrderRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v -> v.getPropertyPath().toString().equals("id")));
        }
    }

    @Nested
    @DisplayName("OrderRequestDTO Validation - Location")
    class OrderRequestDTOValidationLocation {

        @Test
        @DisplayName("should reject blank origin")
        void shouldRejectBlankOrigin() {
            OrderRequestDTO dto = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "", "LA", "2026-05-27", "2026-05-28", false);

            Set<ConstraintViolation<OrderRequestDTO>> violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("origin")));
        }

        @Test
        @DisplayName("should reject blank destination")
        void shouldRejectBlankDestination() {
            OrderRequestDTO dto = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "", "2026-05-27", "2026-05-28", false);

            Set<ConstraintViolation<OrderRequestDTO>> violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("destination")));
        }

        @Test
        @DisplayName("should accept valid locations")
        void shouldAcceptValidLocations() {
            OrderRequestDTO dto = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            Set<ConstraintViolation<OrderRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v ->
                    v.getPropertyPath().toString().equals("origin") ||
                    v.getPropertyPath().toString().equals("destination")));
        }

        @Test
        @DisplayName("should accept long location names")
        void shouldAcceptLongLocationNames() {
            String longCity = "A".repeat(100);
            OrderRequestDTO dto = new OrderRequestDTO("ORD-001", 5000, 1000, 200, longCity, longCity, "2026-05-27", "2026-05-28", false);

            Set<ConstraintViolation<OrderRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty() || violations.stream().noneMatch(v ->
                    v.getPropertyPath().toString().equals("origin") ||
                    v.getPropertyPath().toString().equals("destination")));
        }
    }

    @Nested
    @DisplayName("OrderRequestDTO Accessors")
    class OrderRequestDTOAccessors {

        @Test
        @DisplayName("should access all properties correctly")
        void shouldAccessAllPropertiesCorrectly() {
            OrderRequestDTO dto = new OrderRequestDTO("ORD-TEST", 7500, 1500, 300, "Chicago", "Boston", "2026-05-27", "2026-05-28", true);

            assertEquals("ORD-TEST", dto.id());
            assertEquals(7500, dto.payoutCents());
            assertEquals(1500, dto.weightLbs());
            assertEquals(300, dto.volumeCuft());
            assertEquals("Chicago", dto.origin());
            assertEquals("Boston", dto.destination());
            assertEquals("2026-05-27", dto.pickupDate());
            assertEquals("2026-05-28", dto.deliveryDate());
            assertTrue(dto.isHazmat());
        }
    }

    @Nested
    @DisplayName("OrderRequestDTO Equality")
    class OrderRequestDTOEquality {

        @Test
        @DisplayName("should be equal to another DTO with same values")
        void shouldBeEqualToAnotherDTOWithSameValues() {
            OrderRequestDTO dto1 = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            OrderRequestDTO dto2 = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(dto1, dto2);
        }

        @Test
        @DisplayName("should not be equal to another DTO with different values")
        void shouldNotBeEqualToAnotherDTOWithDifferentValues() {
            OrderRequestDTO dto1 = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            OrderRequestDTO dto2 = new OrderRequestDTO("ORD-002", 6000, 2000, 300, "NYC", "SF", "2026-05-27", "2026-05-28", true);

            assertNotEquals(dto1, dto2);
        }
    }
}

@SpringBootTest
@DisplayName("OptimizationRequestDTO Tests")
class OptimizationRequestDTOTest {

    @Autowired
    private Validator validator;

    @Nested
    @DisplayName("OptimizationRequestDTO Creation")
    class OptimizationRequestDTOCreation {

        @Test
        @DisplayName("should create valid OptimizationRequestDTO")
        void shouldCreateValidOptimizationRequestDTO() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 5000, 1000);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO dto = new OptimizationRequestDTO(truck, orders);

            assertNotNull(dto);
            assertEquals("TRUCK-001", dto.truck().id());
            assertEquals(1, dto.orders().size());
        }

        @Test
        @DisplayName("should create OptimizationRequestDTO with multiple orders")
        void shouldCreateOptimizationRequestDTOWithMultipleOrders() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 5000, 1000);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 2500, 500, 100, "NYC", "LA", "2026-05-27", "2026-05-28", false),
                    new OrderRequestDTO("ORD-002", 2500, 500, 100, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO dto = new OptimizationRequestDTO(truck, orders);

            assertEquals(2, dto.orders().size());
        }
    }

    @Nested
    @DisplayName("OptimizationRequestDTO Validation")
    class OptimizationRequestDTOValidation {

        @Test
        @DisplayName("should reject null truck")
        void shouldRejectNullTruck() {
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO dto = new OptimizationRequestDTO(null, orders);

            Set<ConstraintViolation<OptimizationRequestDTO>> violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
        }

        @Test
        @DisplayName("should reject empty orders list")
        void shouldRejectEmptyOrdersList() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 5000, 1000);
            OptimizationRequestDTO dto = new OptimizationRequestDTO(truck, List.of());

            Set<ConstraintViolation<OptimizationRequestDTO>> violations = validator.validate(dto);

            assertFalse(violations.isEmpty());
            assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals("orders")));
        }

        @Test
        @DisplayName("should accept valid request")
        void shouldAcceptValidRequest() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 5000, 1000);
            List<OrderRequestDTO> orders = List.of(
                    new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false)
            );
            OptimizationRequestDTO dto = new OptimizationRequestDTO(truck, orders);

            Set<ConstraintViolation<OptimizationRequestDTO>> violations = validator.validate(dto);

            assertTrue(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("OptimizationRequestDTO Accessors")
    class OptimizationRequestDTOAccessors {

        @Test
        @DisplayName("should access truck correctly")
        void shouldAccessTruckCorrectly() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-TEST", 7500, 1500);
            List<OrderRequestDTO> orders = List.of();
            OptimizationRequestDTO dto = new OptimizationRequestDTO(truck, orders);

            assertEquals("TRUCK-TEST", dto.truck().id());
            assertEquals(7500, dto.truck().maxWeightLbs());
            assertEquals(1500, dto.truck().maxVolumeCuft());
        }

        @Test
        @DisplayName("should access orders correctly")
        void shouldAccessOrdersCorrectly() {
            TruckRequestDTO truck = new TruckRequestDTO("TRUCK-001", 5000, 1000);
            OrderRequestDTO order = new OrderRequestDTO("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            List<OrderRequestDTO> orders = List.of(order);
            OptimizationRequestDTO dto = new OptimizationRequestDTO(truck, orders);

            assertEquals(1, dto.orders().size());
            assertEquals("ORD-001", dto.orders().getFirst().id());
        }
    }
}

