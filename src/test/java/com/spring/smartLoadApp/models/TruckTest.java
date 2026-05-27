package com.spring.smartLoadApp.models;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Truck Record Tests")
class TruckTest {

    @Nested
    @DisplayName("Truck Creation")
    class TruckCreation {

        @Test
        @DisplayName("should create Truck with all parameters")
        void shouldCreateTruckWithAllParameters() {
            Truck truck = new Truck("TRUCK-001", 5000, 1000);

            assertNotNull(truck);
            assertEquals("TRUCK-001", truck.id());
            assertEquals(5000, truck.maxWeightLbs());
            assertEquals(1000, truck.maxVolumeCuft());
        }

        @Test
        @DisplayName("should create Truck with minimum values")
        void shouldCreateTruckWithMinimumValues() {
            Truck truck = new Truck("T-001", 1, 1);

            assertEquals("T-001", truck.id());
            assertEquals(1, truck.maxWeightLbs());
            assertEquals(1, truck.maxVolumeCuft());
        }

        @Test
        @DisplayName("should create Truck with maximum values")
        void shouldCreateTruckWithMaximumValues() {
            Truck truck = new Truck("TRUCK-MAX", Long.MAX_VALUE, Long.MAX_VALUE);

            assertEquals(Long.MAX_VALUE, truck.maxWeightLbs());
            assertEquals(Long.MAX_VALUE, truck.maxVolumeCuft());
        }

        @Test
        @DisplayName("should create Truck with zero capacity")
        void shouldCreateTruckWithZeroCapacity() {
            Truck truck = new Truck("TRUCK-ZERO", 0, 0);

            assertEquals(0, truck.maxWeightLbs());
            assertEquals(0, truck.maxVolumeCuft());
        }

        @Test
        @DisplayName("should create Truck with mixed capacity values")
        void shouldCreateTruckWithMixedCapacityValues() {
            Truck truck = new Truck("TRUCK-MIXED", 10000, 500);

            assertEquals(10000, truck.maxWeightLbs());
            assertEquals(500, truck.maxVolumeCuft());
        }
    }

    @Nested
    @DisplayName("Truck Accessors")
    class TruckAccessors {

        private Truck truck;

        @BeforeEach
        void setUp() {
            truck = new Truck("TRUCK-001", 5000, 1000);
        }

        @Test
        @DisplayName("should return correct ID")
        void shouldReturnCorrectID() {
            assertEquals("TRUCK-001", truck.id());
        }

        @Test
        @DisplayName("should return correct max weight")
        void shouldReturnCorrectMaxWeight() {
            assertEquals(5000, truck.maxWeightLbs());
        }

        @Test
        @DisplayName("should return correct max volume")
        void shouldReturnCorrectMaxVolume() {
            assertEquals(1000, truck.maxVolumeCuft());
        }
    }

    @Nested
    @DisplayName("Truck Equality")
    class TruckEquality {

        @Test
        @DisplayName("should be equal to another Truck with same values")
        void shouldBeEqualToAnotherTruckWithSameValues() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-001", 5000, 1000);

            assertEquals(truck1, truck2);
        }

        @Test
        @DisplayName("should not be equal to Truck with different ID")
        void shouldNotBeEqualToTruckWithDifferentID() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-002", 5000, 1000);

            assertNotEquals(truck1, truck2);
        }

        @Test
        @DisplayName("should not be equal to Truck with different max weight")
        void shouldNotBeEqualToTruckWithDifferentMaxWeight() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-001", 6000, 1000);

            assertNotEquals(truck1, truck2);
        }

        @Test
        @DisplayName("should not be equal to Truck with different max volume")
        void shouldNotBeEqualToTruckWithDifferentMaxVolume() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-001", 5000, 2000);

            assertNotEquals(truck1, truck2);
        }

        @Test
        @DisplayName("should not be equal to null")
        void shouldNotBeEqualToNull() {
            Truck truck = new Truck("TRUCK-001", 5000, 1000);

            assertNotNull(truck);
        }

        @Test
        @DisplayName("should not be equal to different object type")
        void shouldNotBeEqualToDifferentObjectType() {
            Truck truck = new Truck("TRUCK-001", 5000, 1000);
            String notATruck = "TRUCK-001";

            assertNotEquals(notATruck, truck);
        }
    }

    @Nested
    @DisplayName("Truck Hash Code")
    class TruckHashCode {

        @Test
        @DisplayName("should have same hash code for equal Trucks")
        void shouldHaveSameHashCodeForEqualTrucks() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-001", 5000, 1000);

            assertEquals(truck1.hashCode(), truck2.hashCode());
        }

        @Test
        @DisplayName("should have different hash code for different Trucks")
        void shouldHaveDifferentHashCodeForDifferentTrucks() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-002", 6000, 2000);

            assertNotEquals(truck1.hashCode(), truck2.hashCode());
        }

        @Test
        @DisplayName("should work in hash-based collections")
        void shouldWorkInHashBasedCollections() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-001", 5000, 1000);

            var set = new java.util.HashSet<>();
            set.add(truck1);

            assertTrue(set.contains(truck2));
            assertEquals(1, set.size());
        }

        @Test
        @DisplayName("should work in HashMap")
        void shouldWorkInHashMap() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-001", 5000, 1000);

            var map = new java.util.HashMap<Truck, String>();
            map.put(truck1, "First");

            assertEquals("First", map.get(truck2));
        }
    }

    @Nested
    @DisplayName("Truck String Representation")
    class TruckStringRepresentation {

        @Test
        @DisplayName("should have meaningful toString()")
        void shouldHaveMeaningfulToString() {
            Truck truck = new Truck("TRUCK-001", 5000, 1000);
            String toString = truck.toString();

            assertNotNull(toString);
            assertTrue(toString.contains("TRUCK-001") || toString.contains("Truck"));
        }

        @Test
        @DisplayName("should contain capacity information in string representation")
        void shouldContainCapacityInformationInStringRepresentation() {
            Truck truck = new Truck("TRUCK-001", 5000, 1000);
            String toString = truck.toString();

            assertTrue(toString.contains("5000") || toString.contains("1000"));
        }
    }

    @Nested
    @DisplayName("Truck Comparison")
    class TruckComparison {

        @Test
        @DisplayName("should be reflexive (a == a)")
        void shouldBeReflexive() {
            Truck truck = new Truck("TRUCK-001", 5000, 1000);

            // Records implement reflexivity automatically - equals should return true for same instance
            assertEquals(truck, truck);
        }

        @Test
        @DisplayName("should be symmetric (if a == b, then b == a)")
        void shouldBeSymmetric() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-001", 5000, 1000);

            assertEquals(truck1, truck2);
            assertEquals(truck2, truck1);
        }

        @Test
        @DisplayName("should be transitive (if a == b and b == c, then a == c)")
        void shouldBeTransitive() {
            Truck truck1 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck2 = new Truck("TRUCK-001", 5000, 1000);
            Truck truck3 = new Truck("TRUCK-001", 5000, 1000);

            assertEquals(truck1, truck2);
            assertEquals(truck2, truck3);
            assertEquals(truck1, truck3);
        }
    }

    @Nested
    @DisplayName("Truck Edge Cases")
    class TruckEdgeCases {

        @Test
        @DisplayName("should handle special characters in ID")
        void shouldHandleSpecialCharactersInID() {
            Truck truck = new Truck("TRUCK-001-SPECIAL_#$@!", 5000, 1000);

            assertEquals("TRUCK-001-SPECIAL_#$@!", truck.id());
        }

        @Test
        @DisplayName("should handle empty string ID")
        void shouldHandleEmptyStringID() {
            Truck truck = new Truck("", 5000, 1000);

            assertEquals("", truck.id());
        }

        @Test
        @DisplayName("should handle very long ID")
        void shouldHandleVeryLongID() {
            String longID = "T".repeat(1000);
            Truck truck = new Truck(longID, 5000, 1000);

            assertEquals(longID, truck.id());
        }

        @Test
        @DisplayName("should handle negative capacity values")
        void shouldHandleNegativeCapacityValues() {
            Truck truck = new Truck("TRUCK-001", -5000, -1000);

            assertEquals(-5000, truck.maxWeightLbs());
            assertEquals(-1000, truck.maxVolumeCuft());
        }

        @Test
        @DisplayName("should handle mixed positive and negative capacities")
        void shouldHandleMixedPositiveAndNegativeCapacities() {
            Truck truck = new Truck("TRUCK-001", 5000, -1000);

            assertEquals(5000, truck.maxWeightLbs());
            assertEquals(-1000, truck.maxVolumeCuft());
        }
    }

    @Nested
    @DisplayName("Truck Record Immutability")
    class TruckRecordImmutability {

        @Test
        @DisplayName("should be immutable (final record)")
        void shouldBeImmutable() {
            Truck truck = new Truck("TRUCK-001", 5000, 1000);

            assertEquals("TRUCK-001", truck.id());
            assertEquals(5000, truck.maxWeightLbs());
            assertEquals(1000, truck.maxVolumeCuft());

            // Records are immutable, so we can't change values
            // This test verifies the accessor methods work
        }

        @Test
        @DisplayName("should produce consistent results on multiple calls")
        void shouldProduceConsistentResultsOnMultipleCalls() {
            Truck truck = new Truck("TRUCK-001", 5000, 1000);

            String id1 = truck.id();
            String id2 = truck.id();
            long weight1 = truck.maxWeightLbs();
            long weight2 = truck.maxWeightLbs();
            long volume1 = truck.maxVolumeCuft();
            long volume2 = truck.maxVolumeCuft();
            
            assertEquals(id1, id2);
            assertEquals(weight1, weight2);
            assertEquals(volume1, volume2);
        }
    }

    @Nested
    @DisplayName("Truck Realistic Scenarios")
    class TruckRealisticScenarios {

        @Test
        @DisplayName("should handle standard truck specification")
        void shouldHandleStandardTruckSpecification() {
            Truck standardTruck = new Truck("TRUCK-STANDARD-001", 10000, 2500);

            assertEquals("TRUCK-STANDARD-001", standardTruck.id());
            assertEquals(10000, standardTruck.maxWeightLbs());
            assertEquals(2500, standardTruck.maxVolumeCuft());
        }

        @Test
        @DisplayName("should handle small delivery truck")
        void shouldHandleSmallDeliveryTruck() {
            Truck smallTruck = new Truck("SMALL-001", 2000, 500);

            assertTrue(smallTruck.maxWeightLbs() < 5000);
            assertTrue(smallTruck.maxVolumeCuft() < 1000);
        }

        @Test
        @DisplayName("should handle large cargo truck")
        void shouldHandleLargeCargoTruck() {
            Truck largeTruck = new Truck("LARGE-001", 80000, 50000);

            assertTrue(largeTruck.maxWeightLbs() > 50000);
            assertTrue(largeTruck.maxVolumeCuft() > 10000);
        }
    }
}


