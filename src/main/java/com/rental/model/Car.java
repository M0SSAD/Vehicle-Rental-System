package com.rental.model;

public class Car extends Vehicle implements Insurable{
    private int doors;
    private boolean hasAC;
    private double insurancePercentage;

    public Car(
        String vehicleIdInput, 
        String brandInput, 
        String modelInput,
        double baseRateInput, 
        double insurance, 
        int doorsInput,
        boolean  hasAcInput 
    ) throws IllegalArgumentException {
        super(vehicleIdInput, brandInput, modelInput, baseRateInput);
        if(insurance < 0) {
            throw new IllegalArgumentException("Insurance rate cannot be less than zero.");
        }

        if(doorsInput <= 0) {
            throw new IllegalArgumentException("Number Of Doors is Wrong. (Make Sure It Is More Than ZERO)");
        }

        if(modelInput == null || modelInput.isEmpty()) {
            throw new IllegalArgumentException("You must enter the model of the car.");
        }
        insurancePercentage = insurance;
        doors = doorsInput;
        hasAC = hasAcInput;
    }
    public Car(
        String vehicleIdInput, 
        String brandInput, 
        String modelInput,
        double baseRateInput, 
        int doorsInput,
        boolean  hasAcInput 
    ) {
        this(vehicleIdInput, brandInput, modelInput, baseRateInput, defaultInsurancePercentage, doorsInput, hasAcInput);
    }

    public Car(
        String vehicleIdInput, 
        String brandInput, 
        String modelInput,
        double baseRateInput, 
        double insurance, 
        int doorsInput,
        boolean  hasAcInput, 
        boolean isAvailable,
        boolean isLoading
    ) {
        super(vehicleIdInput, brandInput, modelInput, baseRateInput, isAvailable, isLoading);
        this.insurancePercentage = insurance;
        this.doors = doorsInput;
        this.hasAC = hasAcInput;
    }
    
    @Override
    public double calculateRentalCost(int days){
        return getBaseRate() * days;
    }
    @Override
    public double calculateInsuranceCost(int days){
        return (insurancePercentage/100) * calculateRentalCost(days);
    }

    @Override
    public void displayDetails(){
        System.out.println("Details of " + getVehicleBrand() + " " + getVehicleModel() + ":");
        System.out.println("Car ID: "+ getVehicleId());
        System.out.println("Daily Rate: $" + getBaseRate());
        System.out.println("Doors: " + this.doors);
        System.out.println("AC: " + (hasAC ? "Yes" : "No"));
    }

    @Override
    public String toCSV() {
        // CSV Format: CAR,model,id,brand,rate,insurancePercentage,doors,hasAC
        // Example: CAR,Camry,C-001,Toyota,60.0,10.0,4,true
        return "CAR" + "," + super.toCSV() + "," + this.insurancePercentage +  "," + this.doors + "," + hasAC;
    }


    //Getters and Setters
    public int getNumberOfDoors() {
        return doors;
    }
    public double getInsurancePercentage() {
        return insurancePercentage;
    }
    public boolean hasAC() {
        return hasAC;
    }

    public void setAC(boolean status) {
        hasAC = status;
    }

    public void setInsurancePercentage(int newValue) {
        insurancePercentage = newValue;
    }


}
