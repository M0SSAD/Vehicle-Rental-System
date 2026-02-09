package com.rental.model;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;


public class Customer {
    private String customerId;
    private String name;
    private String phoneNumber;
    private String email;
    private String passwordHash;
    private List<String> rentalHistory;

    // Pattern to make the Ids of customers like C-001, C-002, C-123 etc.
    private static final String ID_PATTERN_REGEX = "^C-\\d{3,}$"; 
    private static final Pattern ID_PATTERN = Pattern.compile(ID_PATTERN_REGEX);
    // Pattern to validate email addresses.
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
    private static final Pattern PATTERN = Pattern.compile(EMAIL_REGEX);

    public Customer(String Id, String nameInput, String phoneInput, String emailInput, String passwordInput) {
        if (!isValidId(Id)) {
            throw new IllegalArgumentException("Invalid Customer ID: " + Id + "\nIt Must Follows This Pattern ('C-xxx').");
        }

        if (nameInput == null || nameInput.isEmpty()) {
            throw new IllegalArgumentException("Invalid Name: " + nameInput);
        }

        if (!isValidEmail(emailInput)) {
            throw new IllegalArgumentException("Invalid email format: " + emailInput);
        }

        if(phoneInput == null || phoneInput.isEmpty() || phoneInput.length() != 11) {
            throw new IllegalArgumentException("Invalid Phone Number: " + phoneInput);
        }   

        if (passwordInput == null || passwordInput.length() < 4) {
            throw new IllegalArgumentException("Password too short.");
        }

        customerId = Id;
        name = nameInput;
        phoneNumber = phoneInput;
        email = emailInput;
        passwordHash = Integer.toString(passwordInput.hashCode());
        rentalHistory = new ArrayList<>();
    }

    public Customer(String id, String nameInput, String phoneInput, String emailInput, String storedHash, boolean isLoading) {
        this.customerId = id;
        this.name = nameInput;
        this.phoneNumber = phoneInput;
        this.email = emailInput;
        this.passwordHash = storedHash; // Already hashed in the file
        this.rentalHistory = new ArrayList<>();
    }

    public boolean validatePassword(String inputPassword) {
        String inputHash = Integer.toString(inputPassword.hashCode());
        return this.passwordHash.equals(inputHash);
    }

    public static boolean isValidId(String id) {
        return id != null && ID_PATTERN.matcher(id).matches();
    }
    public static boolean isValidEmail(String email) {
        return email != null && PATTERN.matcher(email).matches();
    }

    public void addRental(String details) {
        rentalHistory.add(details);
    }

    public String toCSV() {
        return customerId + "," + name + "," + phoneNumber + "," + email + "," + passwordHash;
    }

    // Getters and Setters
    public String getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getCustomerEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public List<String> getRentalHistory() {
        return new ArrayList<>(rentalHistory); // Returns A Copy of the Array not the Array itself.
    }

    public void clearRentalHistory() {
        rentalHistory.clear();
    }

    @Override
    public String toString() {
        return name + " (" + customerId + ")";
    }
}
