package com.rental;

import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.Before;

import com.rental.model.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * JUnit tests for Vehicle hierarchy demonstrating OOP concepts:
 * - Inheritance (Car, Bike, Van extend Vehicle)
 * - Polymorphism (different calculateRentalCost implementations)
 * - Interface implementation (Insurable)
 * - Comparable and Comparator usage
 */
public class VehicleTest {

    private Car car;
    private Bike bike;
    private Van van;

    @Before
    public void setUp() {
        // Create test vehicles before each test
        car = new Car("V-001", "Toyota", "Camry", 50.0, 10.0, 4, true);
        bike = new Bike("V-002", "Yamaha", "MT-07", 30.0, 8.0, 689, true, "Sport");
        van = new Van("V-003", "Ford", "Transit", 80.0, 12.0, 15.0, 8, true);
    }

    // ==================== VEHICLE CREATION TESTS ====================

    @Test
    public void testCarCreation() {
        assertEquals("V-001", car.getVehicleId());
        assertEquals("Toyota", car.getVehicleBrand());
        assertEquals("Camry", car.getVehicleModel());
        assertEquals(50.0, car.getBaseRate(), 0.01);
        assertTrue(car.isAvailable());
    }

    @Test
    public void testBikeCreation() {
        assertEquals("V-002", bike.getVehicleId());
        assertEquals("Yamaha", bike.getVehicleBrand());
        assertEquals(689, bike.getEngineCC());
        assertEquals("Sport", bike.getBikeType());
    }

    @Test
    public void testVanCreation() {
        assertEquals("V-003", van.getVehicleId());
        assertEquals("Ford", van.getVehicleBrand());
        assertEquals(15.0, van.getCargoCapacity(), 0.01);
        assertEquals(8, van.getPassengerSeats());
    }

    // ==================== VALIDATION TESTS (Exception Handling) ====================

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidVehicleId() {
        // ID must follow pattern V-xxx
        new Car("INVALID", "Toyota", "Camry", 50.0, 4, true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeBaseRate() {
        new Car("V-100", "Toyota", "Camry", -50.0, 4, true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZeroDoors() {
        new Car("V-100", "Toyota", "Camry", 50.0, 0, true);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmptyBikeType() {
        new Bike("V-100", "Yamaha", "MT-07", 30.0, 689, true, "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCargoCapacity() {
        new Van("V-100", "Ford", "Transit", 80.0, -5.0, 8, true);
    }

    // ==================== POLYMORPHISM TESTS ====================

    @Test
    public void testPolymorphicRentalCost() {
        // Car: simple rate * days
        assertEquals(250.0, car.calculateRentalCost(5), 0.01);

        // Bike: 10% discount for rentals > 7 days
        double bikeShortRental = bike.calculateRentalCost(5);  // No discount
        double bikeLongRental = bike.calculateRentalCost(10);  // 10% discount
        assertEquals(150.0, bikeShortRental, 0.01);  // 30 * 5
        assertEquals(270.0, bikeLongRental, 0.01);   // 30 * 10 * 0.9

        // Van: 15% surcharge for cargo > 10 cubic meters
        double vanCost = van.calculateRentalCost(5);
        assertEquals(460.0, vanCost, 0.01);  // 80 * 5 * 1.15
    }

    @Test
    public void testPolymorphismWithBaseType() {
        // Using Vehicle reference to call overridden methods
        Vehicle v1 = car;
        Vehicle v2 = bike;
        Vehicle v3 = van;

        // Each calls its own implementation
        assertNotEquals(v1.calculateRentalCost(5), v2.calculateRentalCost(5));
        assertNotEquals(v2.calculateRentalCost(5), v3.calculateRentalCost(5));
    }

    // ==================== INTERFACE (Insurable) TESTS ====================

    @Test
    public void testInsurableInterface() {
        // All vehicle types implement Insurable
        assertTrue(car instanceof Insurable);
        assertTrue(bike instanceof Insurable);
        assertTrue(van instanceof Insurable);
    }

    @Test
    public void testInsuranceCostCalculation() {
        // Car: 10% of rental cost
        double carInsurance = car.calculateInsuranceCost(5);
        assertEquals(25.0, carInsurance, 0.01);  // 10% of 250

        // Bike: 8% of rental cost
        double bikeInsurance = bike.calculateInsuranceCost(5);
        assertEquals(12.0, bikeInsurance, 0.01);  // 8% of 150

        // Van: 12% of rental cost * 1.2 (commercial surcharge)
        double vanInsurance = van.calculateInsuranceCost(5);
        assertEquals(66.24, vanInsurance, 0.01);  // 12% of 460 * 1.2
    }

    @Test
    public void testDefaultInsurancePercentage() {
        // Using constructor without insurance parameter (should use default 10%)
        Car defaultCar = new Car("V-200", "Honda", "Civic", 40.0, 4, false);
        assertEquals(10.0, defaultCar.getInsurancePercentage(), 0.01);
    }

    // ==================== COMPARABLE TESTS (Generic Sort by Rate) ====================

    @Test
    public void testVehicleComparable() {
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(van);   // Rate: 80
        vehicles.add(car);   // Rate: 50
        vehicles.add(bike);  // Rate: 30

        // Sort using natural ordering (by baseRate - Comparable)
        Collections.sort(vehicles);

        // Should be sorted: bike(30) < car(50) < van(80)
        assertEquals("V-002", vehicles.get(0).getVehicleId()); // Bike
        assertEquals("V-001", vehicles.get(1).getVehicleId()); // Car
        assertEquals("V-003", vehicles.get(2).getVehicleId()); // Van
    }

    // ==================== COMPARATOR TESTS ====================

    @Test
    public void testSortByBrand() {
        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(bike);  // Yamaha
        vehicles.add(van);   // Ford
        vehicles.add(car);   // Toyota

        // Sort using brand Comparator
        Collections.sort(vehicles, Vehicle.byBrand);

        // Should be sorted alphabetically: Ford < Toyota < Yamaha
        assertEquals("Ford", vehicles.get(0).getVehicleBrand());
        assertEquals("Toyota", vehicles.get(1).getVehicleBrand());
        assertEquals("Yamaha", vehicles.get(2).getVehicleBrand());
    }

    @Test
    public void testSortByAvailability() {
        car.setAvailable(false);  // Rented
        bike.setAvailable(true);  // Available
        van.setAvailable(true);   // Available

        List<Vehicle> vehicles = new ArrayList<>();
        vehicles.add(car);
        vehicles.add(bike);
        vehicles.add(van);

        // Sort by availability (available first)
        Collections.sort(vehicles, Vehicle.byAvailability);

        // Available vehicles should come first
        assertTrue(vehicles.get(0).isAvailable());
        assertTrue(vehicles.get(1).isAvailable());
        assertFalse(vehicles.get(2).isAvailable());
    }

    // ==================== ENCAPSULATION TESTS ====================

    @Test
    public void testAvailabilityEncapsulation() {
        assertTrue(car.isAvailable());
        car.setAvailable(false);
        assertFalse(car.isAvailable());
        car.setAvailable(true);
        assertTrue(car.isAvailable());
    }

    // ==================== CSV SERIALIZATION TESTS ====================

    @Test
    public void testCarToCSV() {
        String csv = car.toCSV();
        assertTrue(csv.startsWith("CAR,"));
        assertTrue(csv.contains("V-001"));
        assertTrue(csv.contains("Toyota"));
        assertTrue(csv.contains("Camry"));
    }

    @Test
    public void testBikeToCSV() {
        String csv = bike.toCSV();
        assertTrue(csv.startsWith("BIKE,"));
        assertTrue(csv.contains("Sport"));
    }

    @Test
    public void testVanToCSV() {
        String csv = van.toCSV();
        assertTrue(csv.startsWith("VAN,"));
        assertTrue(csv.contains("15.0")); // cargo capacity
    }
}
