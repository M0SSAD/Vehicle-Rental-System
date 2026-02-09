package com.rental;

import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.Before;

import com.rental.model.*;
import java.time.LocalDateTime;

/**
 * JUnit tests for Customer and Booking classes
 * Tests validation, authentication, and booking workflow
 */
public class CustomerBookingTest {

    private Customer customer;
    private Car car;
    private LocalDateTime now;

    @Before
    public void setUp() {
        customer = new Customer("C-100", "John Doe", "12345678901", "john@test.com", "password123");
        car = new Car("V-001", "Toyota", "Camry", 50.0, 10.0, 4, true);
        now = LocalDateTime.now();
    }

    // ==================== CUSTOMER CREATION TESTS ====================

    @Test
    public void testCustomerCreation() {
        assertEquals("C-100", customer.getCustomerId());
        assertEquals("John Doe", customer.getCustomerName());
        assertEquals("12345678901", customer.getPhoneNumber());
        assertEquals("john@test.com", customer.getCustomerEmail());
    }

    @Test
    public void testCustomerToString() {
        String str = customer.toString();
        assertTrue(str.contains("John Doe"));
        assertTrue(str.contains("C-100"));
    }

    // ==================== CUSTOMER VALIDATION TESTS ====================

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidCustomerId() {
        new Customer("INVALID", "Test User", "12345678901", "test@test.com", "pass123");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmptyCustomerName() {
        new Customer("C-200", "", "12345678901", "test@test.com", "pass123");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidEmail() {
        new Customer("C-200", "Test User", "12345678901", "invalid-email", "pass123");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidPhoneLength() {
        // Phone must be exactly 11 characters
        new Customer("C-200", "Test User", "123", "test@test.com", "pass123");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testShortPassword() {
        // Password must be at least 4 characters
        new Customer("C-200", "Test User", "12345678901", "test@test.com", "abc");
    }

    // ==================== PASSWORD AUTHENTICATION TESTS ====================

    @Test
    public void testPasswordValidation() {
        assertTrue(customer.validatePassword("password123"));
        assertFalse(customer.validatePassword("wrongpassword"));
        assertFalse(customer.validatePassword(""));
    }

    @Test
    public void testPasswordHashing() {
        // Password should be stored as hash, not plain text
        String hash = customer.getPasswordHash();
        assertNotEquals("password123", hash);
        assertTrue(hash.matches("-?\\d+")); // Should be integer string (hashCode)
    }

    // ==================== RENTAL HISTORY TESTS ====================

    @Test
    public void testEmptyRentalHistory() {
        assertTrue(customer.getRentalHistory().isEmpty());
    }

    @Test
    public void testAddRentalToHistory() {
        customer.addRental("Booking B-001: Toyota Camry");
        assertEquals(1, customer.getRentalHistory().size());
        assertTrue(customer.getRentalHistory().get(0).contains("Toyota"));
    }

    @Test
    public void testClearRentalHistory() {
        customer.addRental("Booking 1");
        customer.addRental("Booking 2");
        assertEquals(2, customer.getRentalHistory().size());

        customer.clearRentalHistory();
        assertTrue(customer.getRentalHistory().isEmpty());
    }

    @Test
    public void testRentalHistoryEncapsulation() {
        // getRentalHistory should return a copy, not the original list
        customer.addRental("Booking 1");
        customer.getRentalHistory().clear(); // Try to clear the returned list
        assertEquals(1, customer.getRentalHistory().size()); // Original should be unchanged
    }

    // ==================== BOOKING CREATION TESTS ====================

    @Test
    public void testBookingCreation() {
        Booking booking = new Booking("B-100", customer, car, 5, 250.0, now, now.plusDays(5));

        assertEquals("B-100", booking.getBookingId());
        assertEquals("C-100", booking.getCustomerId());
        assertEquals("V-001", booking.getVehicleId());
        assertEquals(5, booking.getDays());
    }

    @Test
    public void testBookingDates() {
        LocalDateTime start = now;
        LocalDateTime end = now.plusDays(3);

        Booking booking = new Booking("B-101", customer, car, 3, 150.0, start, end);

        assertEquals(start, booking.getStartDate());
        assertEquals(end, booking.getEndDate());
    }

    @Test
    public void testBookingTotalCostWithInsurance() {
        // Total cost should include insurance (calculated in Booking constructor)
        double baseCost = car.calculateRentalCost(5); // 50 * 5 = 250
        Booking booking = new Booking("B-102", customer, car, 5, baseCost, now, now.plusDays(5));

        // Insurance: 10% of 250 = 25, Total = 275
        double expectedTotal = baseCost + car.calculateInsuranceCost(5);
        assertEquals(expectedTotal, booking.getTotalCost(), 0.01);
    }

    // ==================== BOOKING VALIDATION TESTS ====================

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidBookingId() {
        new Booking("INVALID", customer, car, 5, 250.0, now, now.plusDays(5));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullVehicle() {
        new Booking("B-200", customer, null, 5, 250.0, now, now.plusDays(5));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullCustomer() {
        new Booking("B-200", null, car, 5, 250.0, now, now.plusDays(5));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZeroRentalDays() {
        new Booking("B-200", customer, car, 0, 250.0, now, now.plusDays(5));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeRentalDays() {
        new Booking("B-200", customer, car, -3, 250.0, now, now.plusDays(5));
    }

    // ==================== BOOKING CSV SERIALIZATION ====================

    @Test
    public void testBookingToCSV() {
        Booking booking = new Booking("B-103", customer, car, 5, 250.0, now, now.plusDays(5));
        String csv = booking.toCSV();

        assertTrue(csv.contains("B-103"));
        assertTrue(csv.contains("C-100"));
        assertTrue(csv.contains("V-001"));
    }

    // ==================== BOOKING END DATE MODIFICATION ====================

    @Test
    public void testSetEndDate() {
        Booking booking = new Booking("B-104", customer, car, 5, 250.0, now, now.plusDays(5));
        LocalDateTime newEnd = now.plusDays(3); // Early return

        booking.setEndDate(newEnd);
        assertEquals(newEnd, booking.getEndDate());
    }

    // ==================== ID VALIDATION UTILITY TESTS ====================

    @Test
    public void testCustomerIdValidation() {
        assertTrue(Customer.isValidId("C-100"));
        assertTrue(Customer.isValidId("C-999"));
        assertTrue(Customer.isValidId("C-1234")); // More than 3 digits OK

        assertFalse(Customer.isValidId("C-99"));  // Less than 3 digits
        assertFalse(Customer.isValidId("C100"));  // Missing hyphen
        assertFalse(Customer.isValidId("V-100")); // Wrong prefix
        assertFalse(Customer.isValidId(null));
    }

    @Test
    public void testEmailValidation() {
        assertTrue(Customer.isValidEmail("test@example.com"));
        assertTrue(Customer.isValidEmail("user.name@domain.org"));
        assertTrue(Customer.isValidEmail("user+tag@test.co"));

        assertFalse(Customer.isValidEmail("invalid"));       // No @ symbol
        assertFalse(Customer.isValidEmail("@nodomain.com")); // No local part
        assertFalse(Customer.isValidEmail(null));
    }
}
