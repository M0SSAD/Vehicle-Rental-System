package com.rental.model;

import java.util.Comparator;
import java.util.regex.Pattern;

public abstract class Vehicle implements Comparable<Vehicle> {
    private String vehicleId;
    private String brand;
    private String vehicleModel;
    private double baseRate;
    private boolean isAvailable;
    
    // Pattern to make the Ids of vehicles like V-001, V-002, V-123 etc.
    private static final String ID_PATTERN_REGEX = "^V-\\d{3,}$"; 
    private static final Pattern ID_PATTERN = Pattern.compile(ID_PATTERN_REGEX);

    protected Vehicle(String vehicleIdInput, String brandInput, double baseRateInput) throws IllegalArgumentException{
        this(vehicleIdInput, brandInput, "", baseRateInput);
    }
    protected Vehicle(String vehicleIdInput, String brandInput, String vehicleModelInput, double baseRateInput) throws IllegalArgumentException{
        if (baseRateInput <= 0) {
            throw new IllegalArgumentException("Base Rate must be a positive number.");
        }
        if (!isValidId(vehicleIdInput)) {
            throw new IllegalArgumentException("Invalid Vehicle ID: " + vehicleIdInput + "\n It Must Follow This Pattern ('V-xxx').");
        }
        vehicleId = vehicleIdInput;
        brand = brandInput;
        vehicleModel = vehicleModelInput;
        baseRate = baseRateInput;
        isAvailable = true;
    }

    protected Vehicle(String vehicleIdInput, String brandInput, String vehicleModelInput, double baseRateInput, boolean isAvailable, boolean isLoading) {
        this.vehicleId = vehicleIdInput;
        this.brand = brandInput;
        this.vehicleModel = vehicleModelInput;
        this.baseRate = baseRateInput;
        this.isAvailable = isAvailable;
    }
    
    //Abstract method to force every child class of vehicle to implement its own rental cost calculation.
    abstract public double calculateRentalCost(int days);
    //Abstract method to display vehicle details.
    abstract public void displayDetails();

    public String toCSV() {
        return vehicleId + "," + brand + "," + vehicleModel + "," + baseRate + "," + isAvailable;
    }

    public static boolean isValidId(String id) {
        return id != null && ID_PATTERN.matcher(id).matches();
    }
    //Override compareTo to compare the vehicles by their baseRate
    @Override
    public int compareTo(Vehicle other) {
        return Double.compare(this.baseRate, other.baseRate);
    }

    //Getters and Setters
    public String getVehicleId() {
        return vehicleId;
    }
    public String getVehicleBrand() {
        return brand;
    }
    public double getBaseRate() {
        return baseRate;
    }
    public boolean isAvailable() {
        return isAvailable;
    }
    public void setAvailable(boolean status) {
        isAvailable = status;
    }

    public String getVehicleModel() {
        return vehicleModel;
    }
    @Override
    public String toString() {
        return String.format("[%s] %s (Rate: %.2f)", vehicleId, brand, baseRate);
    }

    // 2. static Comparator for Name (A-Z)
    // "Given v1 and v2, compare their models"
    public static final Comparator<Vehicle> byBrand = 
        (v1, v2) -> v1.brand.compareToIgnoreCase(v2.brand);

    // 3. static Comparator for Availability (Available first)
    // "Given v1 and v2, compare their boolean flags"
    public static final Comparator<Vehicle> byAvailability = 
        (v1, v2) -> Boolean.compare(v2.isAvailable, v1.isAvailable);
}
