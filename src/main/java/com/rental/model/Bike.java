package com.rental.model;

public class Bike extends Vehicle implements Insurable {
    private int engineCC;
    private boolean hasHelmetIncluded;
    private String bikeType; // e.g., "Sport", "Cruiser", "Off-road"
    private double insurancePercentage;

    public Bike(
        String vehicleIdInput,
        String brandInput,
        String modelInput,
        double baseRateInput,
        double insurance,
        int engineCC,
        boolean hasHelmetIncluded,
        String bikeType
    ) throws IllegalArgumentException {
        super(vehicleIdInput, brandInput, modelInput, baseRateInput);

        if (insurance < 0) {
            throw new IllegalArgumentException("Insurance rate cannot be less than zero.");
        }
        if (engineCC <= 0) {
            throw new IllegalArgumentException("Engine CC must be a positive number.");
        }
        if (bikeType == null || bikeType.isEmpty()) {
            throw new IllegalArgumentException("Bike type cannot be empty.");
        }
        if (modelInput == null || modelInput.isEmpty()) {
            throw new IllegalArgumentException("You must enter the model of the bike.");
        }

        this.insurancePercentage = insurance;
        this.engineCC = engineCC;
        this.hasHelmetIncluded = hasHelmetIncluded;
        this.bikeType = bikeType;
    }

    // Constructor with default insurance
    public Bike(
        String vehicleIdInput,
        String brandInput,
        String modelInput,
        double baseRateInput,
        int engineCC,
        boolean hasHelmetIncluded,
        String bikeType
    ) {
        this(vehicleIdInput, brandInput, modelInput, baseRateInput, defaultInsurancePercentage, engineCC, hasHelmetIncluded, bikeType);
    }

    // Constructor for loading from CSV
    public Bike(
        String vehicleIdInput,
        String brandInput,
        String modelInput,
        double baseRateInput,
        double insurance,
        int engineCC,
        boolean hasHelmetIncluded,
        String bikeType,
        boolean isAvailable,
        boolean isLoading
    ) {
        super(vehicleIdInput, brandInput, modelInput, baseRateInput, isAvailable, isLoading);
        this.insurancePercentage = insurance;
        this.engineCC = engineCC;
        this.hasHelmetIncluded = hasHelmetIncluded;
        this.bikeType = bikeType;
    }

    @Override
    public double calculateRentalCost(int days) {
        // Bikes have a 10% discount for rentals longer than 7 days
        double baseCost = getBaseRate() * days;
        if (days > 7) {
            baseCost *= 0.9;
        }
        return baseCost;
    }

    @Override
    public double calculateInsuranceCost(int days) {
        return (insurancePercentage / 100) * calculateRentalCost(days);
    }

    @Override
    public double getInsurancePercentage() {
        return insurancePercentage;
    }

    @Override
    public void displayDetails() {
        System.out.println("Details of " + getVehicleBrand() + " " + getVehicleModel() + ":");
        System.out.println("Bike ID: " + getVehicleId());
        System.out.println("Type: " + bikeType);
        System.out.println("Engine: " + engineCC + "cc");
        System.out.println("Daily Rate: $" + getBaseRate());
        System.out.println("Helmet Included: " + (hasHelmetIncluded ? "Yes" : "No"));
    }

    @Override
    public String toCSV() {
        // CSV Format: BIKE,id,brand,model,rate,isAvailable,insurancePercentage,engineCC,hasHelmetIncluded,bikeType
        return "BIKE" + "," + super.toCSV() + "," + insurancePercentage + "," + engineCC + "," + hasHelmetIncluded + "," + bikeType;
    }

    // Getters and Setters
    public int getEngineCC() {
        return engineCC;
    }

    public boolean hasHelmetIncluded() {
        return hasHelmetIncluded;
    }

    public void setHelmetIncluded(boolean hasHelmetIncluded) {
        this.hasHelmetIncluded = hasHelmetIncluded;
    }

    public String getBikeType() {
        return bikeType;
    }

    public void setInsurancePercentage(double newValue) {
        this.insurancePercentage = newValue;
    }
}
