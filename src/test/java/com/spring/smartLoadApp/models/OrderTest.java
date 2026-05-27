package com.spring.smartLoadApp.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Order Record Tests")
class OrderTest {

    @Nested
    @DisplayName("Order Creation")
    class OrderCreation {

        @Test
        @DisplayName("should create Order with all parameters")
        void shouldCreateOrderWithAllParameters() {
            Order order = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertNotNull(order);
            assertEquals("ORD-001", order.id());
            assertEquals(5000, order.payoutCents());
            assertEquals(1000, order.weightLbs());
            assertEquals(200, order.volumeCuft());
            assertEquals("NYC", order.origin());
            assertEquals("LA", order.destination());
            assertEquals("2026-05-27", order.pickupDate());
            assertEquals("2026-05-28", order.deliveryDate());
            assertFalse(order.isHazmat());
        }

        @Test
        @DisplayName("should create Order with hazmat flag set to true")
        void shouldCreateOrderWithHazmatFlagTrue() {
            Order order = new Order("ORD-002", 3000, 500, 100, "NYC", "SF", "2026-05-27", "2026-05-28", true);

            assertTrue(order.isHazmat());
        }

        @Test
        @DisplayName("should create Order with null dates")
        void shouldCreateOrderWithNullDates() {
            Order order = new Order("ORD-003", 2000, 800, 150, "NYC", "Boston", null, null, false);

            assertNull(order.pickupDate());
            assertNull(order.deliveryDate());
        }

        @Test
        @DisplayName("should create Order with zero payout")
        void shouldCreateOrderWithZeroPayout() {
            Order order = new Order("ORD-004", 0, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(0, order.payoutCents());
        }

        @Test
        @DisplayName("should create Order with zero weight")
        void shouldCreateOrderWithZeroWeight() {
            Order order = new Order("ORD-005", 5000, 0, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(0, order.weightLbs());
        }

        @Test
        @DisplayName("should create Order with zero volume")
        void shouldCreateOrderWithZeroVolume() {
            Order order = new Order("ORD-006", 5000, 1000, 0, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(0, order.volumeCuft());
        }

        @Test
        @DisplayName("should create Order with large values")
        void shouldCreateOrderWithLargeValues() {
            Order order = new Order("ORD-007", Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(Long.MAX_VALUE, order.payoutCents());
            assertEquals(Long.MAX_VALUE, order.weightLbs());
            assertEquals(Long.MAX_VALUE, order.volumeCuft());
        }
    }

    @Nested
    @DisplayName("Order Accessors")
    class OrderAccessors {

        private Order order;

        @BeforeEach
        void setUp() {
            order = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
        }

        @Test
        @DisplayName("should return correct ID")
        void shouldReturnCorrectID() {
            assertEquals("ORD-001", order.id());
        }

        @Test
        @DisplayName("should return correct payout cents")
        void shouldReturnCorrectPayoutCents() {
            assertEquals(5000, order.payoutCents());
        }

        @Test
        @DisplayName("should return correct weight pounds")
        void shouldReturnCorrectWeightPounds() {
            assertEquals(1000, order.weightLbs());
        }

        @Test
        @DisplayName("should return correct volume cubic feet")
        void shouldReturnCorrectVolumeCubicFeet() {
            assertEquals(200, order.volumeCuft());
        }

        @Test
        @DisplayName("should return correct origin")
        void shouldReturnCorrectOrigin() {
            assertEquals("NYC", order.origin());
        }

        @Test
        @DisplayName("should return correct destination")
        void shouldReturnCorrectDestination() {
            assertEquals("LA", order.destination());
        }

        @Test
        @DisplayName("should return correct pickup date")
        void shouldReturnCorrectPickupDate() {
            assertEquals("2026-05-27", order.pickupDate());
        }

        @Test
        @DisplayName("should return correct delivery date")
        void shouldReturnCorrectDeliveryDate() {
            assertEquals("2026-05-28", order.deliveryDate());
        }

        @Test
        @DisplayName("should return correct hazmat flag")
        void shouldReturnCorrectHazmatFlag() {
            assertFalse(order.isHazmat());
        }
    }

    @Nested
    @DisplayName("Order Equality")
    class OrderEquality {

        @Test
        @DisplayName("should be equal to another Order with same values")
        void shouldBeEqualToAnotherOrderWithSameValues() {
            Order order1 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            Order order2 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(order1, order2);
        }

        @Test
        @DisplayName("should not be equal to Order with different ID")
        void shouldNotBeEqualToOrderWithDifferentID() {
            Order order1 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            Order order2 = new Order("ORD-002", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertNotEquals(order1, order2);
        }

        @Test
        @DisplayName("should not be equal to Order with different payout")
        void shouldNotBeEqualToOrderWithDifferentPayout() {
            Order order1 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            Order order2 = new Order("ORD-001", 6000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertNotEquals(order1, order2);
        }

        @Test
        @DisplayName("should not be equal to Order with different weight")
        void shouldNotBeEqualToOrderWithDifferentWeight() {
            Order order1 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            Order order2 = new Order("ORD-001", 5000, 2000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertNotEquals(order1, order2);
        }

        @Test
        @DisplayName("should not be equal to Order with different volume")
        void shouldNotBeEqualToOrderWithDifferentVolume() {
            Order order1 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            Order order2 = new Order("ORD-001", 5000, 1000, 300, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertNotEquals(order1, order2);
        }

        @Test
        @DisplayName("should not be equal to Order with different route")
        void shouldNotBeEqualToOrderWithDifferentRoute() {
            Order order1 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            Order order2 = new Order("ORD-001", 5000, 1000, 200, "NYC", "SF", "2026-05-27", "2026-05-28", false);

            assertNotEquals(order1, order2);
        }

        @Test
        @DisplayName("should not be equal to Order with different hazmat flag")
        void shouldNotBeEqualToOrderWithDifferentHazmatFlag() {
            Order order1 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            Order order2 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", true);

            assertNotEquals(order1, order2);
        }
    }

    @Nested
    @DisplayName("Order Hash Code")
    class OrderHashCode {

        @Test
        @DisplayName("should have same hash code for equal Orders")
        void shouldHaveSameHashCodeForEqualOrders() {
            Order order1 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            Order order2 = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(order1.hashCode(), order2.hashCode());
        }

        @Test
        @DisplayName("should work in collections")
        void shouldWorkInCollections() {
            Order order = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            var set = new java.util.HashSet<>();
            set.add(order);

            assertTrue(set.contains(order));
        }
    }

    @Nested
    @DisplayName("Order String Representation")
    class OrderStringRepresentation {

        @Test
        @DisplayName("should have meaningful toString()")
        void shouldHaveMeaningfulToString() {
            Order order = new Order("ORD-001", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);
            String toString = order.toString();

            assertNotNull(toString);
            assertTrue(toString.contains("ORD-001") || toString.contains("Order"));
        }
    }

    @Nested
    @DisplayName("Order Edge Cases")
    class OrderEdgeCases {

        @Test
        @DisplayName("should handle special characters in ID")
        void shouldHandleSpecialCharactersInID() {
            Order order = new Order("ORD-001-SPECIAL_#$", 5000, 1000, 200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals("ORD-001-SPECIAL_#$", order.id());
        }

        @Test
        @DisplayName("should handle long city names")
        void shouldHandleLongCityNames() {
            String longCity = "A".repeat(100);
            Order order = new Order("ORD-001", 5000, 1000, 200, longCity, "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(longCity, order.origin());
        }

        @Test
        @DisplayName("should handle negative values (if allowed by record)")
        void shouldHandleNegativeValues() {
            Order order = new Order("ORD-001", -5000, -1000, -200, "NYC", "LA", "2026-05-27", "2026-05-28", false);

            assertEquals(-5000, order.payoutCents());
            assertEquals(-1000, order.weightLbs());
            assertEquals(-200, order.volumeCuft());
        }
    }
}

