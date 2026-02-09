package com.rental.model;

import java.time.LocalDateTime;
import java.util.regex.Pattern;

public class Booking {
    private String bookingId;
    private Customer customer;
    private Vehicle vehicle;
    private int days;
    private double totalCost;
    private LocalDateTime startDate;
    private LocalDateTime endDate;

    private static final String ID_PATTERN_REGEX = "^B-\\d{3,}$"; 
    private static final Pattern ID_PATTERN = Pattern.compile(ID_PATTERN_REGEX);

    public Booking(String bookingId, Customer customerInput, Vehicle vehicleInput, int days, double cost, LocalDateTime start, LocalDateTime end) {
        if (!ID_PATTERN.matcher(bookingId).matches()) {
            throw new IllegalArgumentException("Invalid Booking ID: " + bookingId + "\n It Must Follow This Pattern ('B-xxx').");
        }

        if (vehicleInput == null) throw new IllegalArgumentException("Vehicle cannot be null.");
        if (customerInput == null) throw new IllegalArgumentException("Customer cannot be null.");
        // if( getCustomer(RentalSystem.getInstance()) == null) {
        //     throw new IllegalArgumentException("Customer with ID " + customerInput.getCustomerId() + " does not exist.");
        // }

        if (days <= 0) {
            throw new IllegalArgumentException("Number of rental days must be a positive integer.");
        }

        totalCost = cost;

        this.bookingId = bookingId;
        this.customer = customerInput;
        this.vehicle = vehicleInput;
        this.days = days;
        this.startDate = start;
        this.endDate = end;
        
        if(vehicleInput instanceof Insurable) {
            totalCost += ((Insurable)vehicleInput).calculateInsuranceCost(days);
        }
    }
    
    public Booking(String bookingId, Customer customerInput, Vehicle vehicleInput, int days, double cost, LocalDateTime start, LocalDateTime end, boolean isLoading) {
        this.bookingId = bookingId;
        this.customer = customerInput;
        this.vehicle = vehicleInput;
        this.days = days;
        this.totalCost = cost;
        this.startDate = start;
        this.endDate = end;
    }

    public String toCSV() {
        return bookingId + "," + customer.getCustomerId() + "," + vehicle.getVehicleId() + "," + days + "," + totalCost + "," + startDate + "," + endDate;
    }


    // Getters
    public String getBookingId() {
        return bookingId;   
    }
    public Customer getCustomer() {
        return customer;
    }
    public Vehicle getVehicle() {
        return vehicle;
    }
    public String getCustomerId() {
        return customer.getCustomerId();
    }
    public String getVehicleId() {
        return vehicle.getVehicleId();
    }
    public int getDays() {
        return days;
    }
    public LocalDateTime getStartDate() {
        return startDate;
    }
    public LocalDateTime getEndDate() {
        return endDate;
    }
    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }
    public double getTotalCost() {
        return totalCost;
    }

    @Override
    public String toString() {
        return String.format("Booking %s: %s %s (From %s Until %s)", bookingId, vehicle.getVehicleBrand(), vehicle.getVehicleModel(), startDate,endDate);
    }
}