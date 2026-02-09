package com.rental.model;

public class Van extends Vehicle implements Insurable {
    private double cargoCapacity; // in cubic meters
    private int passengerSeats;
    private boolean hasSlidingDoor;
    private double insurancePercentage;

    public Van(
        String vehicleIdInput,
        String brandInput,
        String modelInput,
        double baseRateInput,
        double insurance,
        double cargoCapacity,
        int passengerSeats,
        boolean hasSlidingDoor
    ) throws IllegalArgumentException {
        super(vehicleIdInput, brandInput, modelInput, baseRateInput);

        if (insurance < 0) {
            throw new IllegalArgumentException("Insurance rate cannot be less than zero.");
        }
        if (cargoCapacity <= 0) {
            throw new IllegalArgumentException("Cargo capacity must be a positive number.");
        }
        if (passengerSeats <= 0) {
            throw new IllegalArgumentException("Passenger seats must be a positive number.");
        }
        if (modelInput == null || modelInput.isEmpty()) {
            throw new IllegalArgumentException("You must enter the model of the van.");
        }

        this.insurancePercentage = insurance;
        this.cargoCapacity = cargoCapacity;
        this.passengerSeats = passengerSeats;
        this.hasSlidingDoor = hasSlidingDoor;
    }

    // Constructor with default insurance
    public Van(
        String vehicleIdInput,
        String brandInput,
        String modelInput,
        double baseRateInput,
        double cargoCapacity,
        int passengerSeats,
        boolean hasSlidingDoor
    ) {
        this(vehicleIdInput, brandInput, modelInput, baseRateInput, defaultInsurancePercentage, cargoCapacity, passengerSeats, hasSlidingDoor);
    }

    // Constructor for loading from CSV
    public Van(
        String vehicleIdInput,
        String brandInput,
        String modelInput,
        double baseRateInput,
        double insurance,
        double cargoCapacity,
        int passengerSeats,
        boolean hasSlidingDoor,
        boolean isAvailable,
        boolean isLoading
    ) {
        super(vehicleIdInput, brandInput, modelInput, baseRateInput, isAvailable, isLoading);
        this.insurancePercentage = insurance;
        this.cargoCapacity = cargoCapacity;
        this.passengerSeats = passengerSeats;
        this.hasSlidingDoor = hasSlidingDoor;
    }

    @Override
    public double calculateRentalCost(int days) {
        // Vans have a surcharge for large cargo capacity
        double baseCost = getBaseRate() * days;
        if (cargoCapacity > 10) {
            baseCost *= 1.15; // 15% surcharge for large vans
        }
        return baseCost;
    }

    @Override
    public double calculateInsuranceCost(int days) {
        // Vans have higher insurance due to commercial use
        return (insurancePercentage / 100) * calculateRentalCost(days) * 1.2;
    }

    @Override
    public double getInsurancePercentage() {
        return insurancePercentage;
    }

    @Override
    public void displayDetails() {
        System.out.println("Details of " + getVehicleBrand() + " " + getVehicleModel() + ":");
        System.out.println("Van ID: " + getVehicleId());
        System.out.println("Cargo Capacity: " + cargoCapacity + " cubic meters");
        System.out.println("Passenger Seats: " + passengerSeats);
        System.out.println("Daily Rate: $" + getBaseRate());
        System.out.println("Sliding Door: " + (hasSlidingDoor ? "Yes" : "No"));
    }

    @Override
    public String toCSV() {
        // CSV Format: VAN,id,brand,model,rate,isAvailable,insurancePercentage,cargoCapacity,passengerSeats,hasSlidingDoor
        return "VAN" + "," + super.toCSV() + "," + insurancePercentage + "," + cargoCapacity + "," + passengerSeats + "," + hasSlidingDoor;
    }

    // Getters and Setters
    public double getCargoCapacity() {
        return cargoCapacity;
    }

    public int getPassengerSeats() {
        return passengerSeats;
    }

    public boolean hasSlidingDoor() {
        return hasSlidingDoor;
    }

    public void setSlidingDoor(boolean hasSlidingDoor) {
        this.hasSlidingDoor = hasSlidingDoor;
    }

    public void setInsurancePercentage(double newValue) {
        this.insurancePercentage = newValue;
    }
}
