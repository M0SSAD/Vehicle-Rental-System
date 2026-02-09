package com.rental.manager;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import com.rental.model.Bike;
import com.rental.model.Booking;
import com.rental.model.Car;
import com.rental.model.Customer;
import com.rental.model.Payment;
import com.rental.model.Van;
import com.rental.model.Vehicle;

public class RentalSystem {
    // the instance of the system (We want only one system to be running that will control the flow of our program and will interact with the GUI.)
    private static RentalSystem instance;

    private List<Vehicle> vehicleList;
    private List<Customer> customerList;
    private List<Booking> bookingList;
    private List<Payment> paymentList;
    private static final String VEHICLE_FILE = "data/Vehicle.csv";
    private static final String CUSTOMERS_FILE = "data/Customers.csv";
    private static final String BOOKINGS_FILE = "data/Bookings.csv";
    private static final String PAYMENTS_FILE = "data/Payments.csv";

    // Making the constructor private to prevent making instances out of this class.
    private RentalSystem() {
        vehicleList = new ArrayList<>();
        customerList = new ArrayList<>();
        bookingList = new ArrayList<>();
        paymentList = new ArrayList<>();
        loadData(); //Every time the program turns on it loads the data of the cars.
        CheckRentalsStatus(); // Check and update rental statuses on startup.
    }

    // Get the instance of our system.
    public static RentalSystem getInstance(){
        if (instance == null) {
            instance = new RentalSystem();
        }
        return instance;
    }

    public void addVehicle(Vehicle v) throws IllegalArgumentException{
        // Prevent adding the same Id twice.
        if (findVehicleById(v.getVehicleId()) != null) {
            throw new IllegalArgumentException("This Id Already Exists.");
        }
        vehicleList.add(v);
        saveData();
    }

    public void removeVehicle(String vehicleId) {
        Vehicle v = findVehicleById(vehicleId);
        if (v == null) {
            throw new NoSuchElementException("Vehicle Wasn't Found!");
        }

        if (!v.isAvailable()) {
            throw new IllegalStateException("Cannot remove vehicle. It is currently rented!");
        }

        vehicleList.remove(v);
        saveData();
    }
    
    // Helper Function to search lineary, (WILL BE CHANGED ONCE THE STORING METHOD IS CHANGED FROM ARRAYLIST TO GRAPH)
    public Vehicle findVehicleById(String id) {
        for(Vehicle v: vehicleList){
            if (v.getVehicleId().equalsIgnoreCase(id)) {
                return v;
            }
        }
        return null;
    }

    public List<Vehicle> getAllVehicles() {
        return new ArrayList<>(vehicleList); // Return a copy of the list to keep the data safe from tampering.
    }

    public Customer addCustomer(String name, String phone, String email, String password) {
        for (Customer c : customerList) {
            if (c.getPhoneNumber().equals(phone)) throw new IllegalArgumentException("Phone already used.");
        }

        String newId = "C-" + (100 + customerList.size());

        Customer newCustomer = new Customer(newId, name, phone, email, password);
        customerList.add(newCustomer);
        saveData();
        return newCustomer;
    }

    public Customer login(String phone, String password) {
        if (phone.equals("admin") && password.equals("admin123")) {
            return new Customer("ADMIN", "Administrator", "000", "admin@sys.com", "hash", true);
        }

        Customer c = findCustomerByPhone(phone);
        if (c != null) {
            if (c.validatePassword(password)) {
                return c;
            } else {
                throw new IllegalArgumentException("Incorrect password.");
            }
        }

        throw new IllegalArgumentException("Phone number not registered.");
    }

    public Customer findCustomerById(String id) {
        for (Customer c : customerList) {
            if (c.getCustomerId().equalsIgnoreCase(id)) {
                return c;
            }
        }
        return null;
    }

    public Customer findCustomerByPhone(String phone) {
        for (Customer c : customerList) {
            if (c.getPhoneNumber().equals(phone)) {
                return c;
            }
        }
        return null;
    }
    
    // public void rentVehicle(Booking b) {
    //     if (!b.getVehicle().isAvailable()) {
    //         throw new IllegalStateException("Vehicle is already rented!");
    //     }
    //     b.getVehicle().setAvailable(false);
    //     b.getCustomer().addRental(b.toString());
    //     bookingList.add(b);
    //     saveData();
    // }

    public void rentVehicle(Booking b, Payment.PaymentMethod method) {
        // 1. Validation Checks
        if (!b.getVehicle().isAvailable()) {
            throw new IllegalStateException("Vehicle is already rented!");
        }
        
        // 2. Create the Payment Record (Initially PENDING)
        // We use the booking ID and total cost from the Booking object
        Payment payment = addPayment(b.getBookingId(), b.getTotalCost(), method);

        try {
            // 3. Process the Payment
            // In a real app, this would call an API (Stripe/PayPal). 
            // Here, we simulate the logic inside the Payment class.
            payment.processPayment(); 

            // 4. If Payment Succeeded, Finalize Booking
            if (payment.getStatus() == Payment.PaymentStatus.COMPLETED) {
                b.getVehicle().setAvailable(false);
                b.getCustomer().addRental(b.toString());
                bookingList.add(b);
                
                // System.out.println("Payment Successful: " + payment.getPaymentId());
                // System.out.println("Booking Confirmed: " + b.getBookingId());
                
                // Save EVERYTHING (Vehicles, Bookings, Payments, Customers)
                saveData(); 
            } else {
                throw new IllegalStateException("Payment failed. Booking cannot be completed.");
            }

        } catch (Exception e) {
            // If anything goes wrong, ensure the payment is marked failed (if not already)
            if (payment.getStatus() != Payment.PaymentStatus.COMPLETED) {
                payment.failPayment();
                saveData(); // Save the failed payment record for audit logs
            }
            // Re-throw the error so the UI knows to show an alert
            throw new IllegalStateException("Transaction Failed: " + e.getMessage());
        }
    }

    public void returnVehicle(Vehicle v, Customer c) {
        // 1. Basic Status Check
        if (v.isAvailable()) {
            throw new IllegalStateException("This car is already available.");
        }

        // 2. Ownership Check 
        boolean isRenter = false;
        LocalDateTime now = LocalDateTime.now();

        for (Booking b : bookingList) {
            if (b.getVehicleId().equals(v.getVehicleId()) && !now.isAfter(b.getEndDate())) {
                
                if (b.getCustomerId().equals(c.getCustomerId())) {
                    isRenter = true;
                    b.setEndDate(now); // Update return date to now
                    refreshCustomerHistory(c); // Refresh rental history to reflect updated return date
                    break;
                }
            }
        }

        if (!isRenter) {
            throw new IllegalArgumentException("Permission Denied: You are not the active renter of this vehicle.");
        }

        v.setAvailable(true);
        // System.out.println("Vehicle " + v.getVehicleId() + " returned manually by " + c.getCustomerName());

        saveData();
    }

    private void refreshCustomerHistory(Customer c) {
        c.clearRentalHistory(); // Requires the new method in Customer.java
        
        for (Booking b : bookingList) {
            if (b.getCustomerId().equals(c.getCustomerId())) {
                c.addRental(b.toString()); // Re-adds the booking with the UPDATED date string
            }
        }
    }

    public LocalDateTime getReturnDate(String vehicleId) {
        LocalDateTime now = LocalDateTime.now();
        
        for (Booking b : bookingList) {
            // Check if this booking is for the car AND is still active
            if (b.getVehicleId().equals(vehicleId) && !now.isAfter(b.getEndDate())) {
                return b.getEndDate();
            }
        }
        return null; // No active booking found
    }

    private void CheckRentalsStatus() {
        boolean stateChanged = false;
        LocalDateTime now = LocalDateTime.now();

        // Create a map to track if a vehicle ID *should* be rented
        Map<String, Boolean> activeRentals = new HashMap<>();

        // Scan ALL bookings to find active ones
        for (Booking b : bookingList) {
            boolean isActive = !now.isAfter(b.getEndDate());
            
            if (isActive) {
                activeRentals.put(b.getVehicleId(), true);
            }
        }

        for (Vehicle v : vehicleList) {
            boolean shouldBeRented = activeRentals.containsKey(v.getVehicleId());
            boolean shouldBeAvailable = !shouldBeRented;

            if (v.isAvailable() != shouldBeAvailable) {
                System.out.println("Auto-Correcting Status for " + v.getVehicleId() + 
                                   ": " + (shouldBeAvailable ? "Available" : "Rented"));
                v.setAvailable(shouldBeAvailable);
                stateChanged = true;
            }
        }

        if (stateChanged) {
            saveData();
        }
    }

    private void loadData(){
        File vehicleFile = new File(VEHICLE_FILE);
        if(!vehicleFile.exists()){
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(vehicleFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                String type = parts[0];
                // CSV Format We Used In The Vehicle Class
                String id = parts[1];
                String brand = parts[2];
                String model = parts[3];
                double rate = Double.parseDouble(parts[4]);
                boolean isAvail = Boolean.parseBoolean(parts[5]);

                if(type.equals("CAR")) {
                    double insurancePercentage = Double.parseDouble(parts[6]);
                    int doors = Integer.parseInt(parts[7]);
                    boolean hasAC = Boolean.parseBoolean(parts[8]);

                    Car c = new Car(id, brand, model, rate, insurancePercentage, doors, hasAC, isAvail, true);
                    vehicleList.add(c);

                } else if(type.equals("BIKE")) {
                    double insurancePercentage = Double.parseDouble(parts[6]);
                    int engineCC = Integer.parseInt(parts[7]);
                    boolean hasHelmet = Boolean.parseBoolean(parts[8]);
                    String bikeType = parts[9];

                    Bike b = new Bike(id, brand, model, rate, insurancePercentage, engineCC, hasHelmet, bikeType, isAvail, true);
                    vehicleList.add(b);

                } else if(type.equals("VAN")) {
                    double insurancePercentage = Double.parseDouble(parts[6]);
                    double cargoCapacity = Double.parseDouble(parts[7]);
                    int passengerSeats = Integer.parseInt(parts[8]);
                    boolean hasSlidingDoor = Boolean.parseBoolean(parts[9]);

                    Van v = new Van(id, brand, model, rate, insurancePercentage, cargoCapacity, passengerSeats, hasSlidingDoor, isAvail, true);
                    vehicleList.add(v);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading database: " + e.getMessage());
        }
        
        File customerFile = new File(CUSTOMERS_FILE);
        if(!customerFile.exists()){
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(customerFile))) {
            String line;
            // Inside loadData() -> Customer File Loop
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                
                // 1. TRIM whitespace
                String customerId = parts[0].trim();
                
                // 2. REMOVE BOM (Invisible character added by text editors)
                if (customerId.startsWith("\uFEFF")) {
                    customerId = customerId.substring(1);
                }
                
                String name = parts[1].trim();
                String phoneNumber = parts[2].trim();
                String email = parts[3].trim();
                String passwordHash = parts[4].trim();

                // Debugging: See exactly what the system holds
                System.out.println("Loaded Customer: '" + customerId + "'"); 

                Customer c = new Customer(customerId, name, phoneNumber, email, passwordHash, true);
                customerList.add(c);
            }
        } catch (IOException e) {
            System.err.println("Error loading customers database: " + e.getMessage());
        }
        
        File bookingFile = new File(BOOKINGS_FILE);
        if(!bookingFile.exists()){
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(bookingFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                String bookingId = parts[0];
                Customer customer = findCustomerById(parts[1]);
                Vehicle vehicle = findVehicleById(parts[2]);
                if (vehicle == null) {
                    System.err.println("Warning: Skipping corrupt booking " + bookingId + " (Vehicle not found).");
                    continue; // Skip this line and go to the next booking
                }
                int rentalDays = Integer.parseInt(parts[3]);
                double totalCost = Double.parseDouble(parts[4]);
                LocalDateTime rentalDate = java.time.LocalDateTime.parse(parts[5]);
                LocalDateTime returnDate = java.time.LocalDateTime.parse(parts[6]);


                Booking b = new Booking(bookingId, customer, vehicle, rentalDays, totalCost, rentalDate, returnDate, true);
                bookingList.add(b);

                if (customer != null) {
                    customer.addRental(b.toString());
                }

            }
        } catch (IOException e) {
            System.err.println("Error loading bookings database: " + e.getMessage());
        }

        // Load Payments
        File paymentFile = new File(PAYMENTS_FILE);
        if(!paymentFile.exists()){
            return;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(paymentFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 2) continue;
                String paymentId = parts[0];
                String bookingId = parts[1];
                double amount = Double.parseDouble(parts[2]);
                Payment.PaymentMethod method = Payment.PaymentMethod.valueOf(parts[3]);
                Payment.PaymentStatus status = Payment.PaymentStatus.valueOf(parts[4]);
                LocalDateTime paymentDate = LocalDateTime.parse(parts[5]);

                Payment p = new Payment(paymentId, bookingId, amount, method, status, paymentDate, true);
                paymentList.add(p);
            }
        } catch (IOException e) {
            System.err.println("Error loading payments database: " + e.getMessage());
        }
    }
    // public void saveData() {
    //     try(BufferedWriter bw = new BufferedWriter(new FileWriter(VEHICLE_FILE))) {
    //         for(Vehicle v : vehicleList) {
    //             bw.write(v.toCSV());
    //             bw.newLine();
    //         }
    //     } catch (IOException e) {
    //         System.err.println("Error saving database: " + e.getMessage());
    //     }
    // }

    public void saveData() {
        try {
            File file = new File(VEHICLE_FILE);
            
            // Check if the parent folder exists; if not, create it
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs(); 
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                for (Vehicle v : vehicleList) {
                    bw.write(v.toCSV());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving database: " + e.getMessage());
        }
        try {
            File file = new File(CUSTOMERS_FILE);
            
            // Check if the parent folder exists; if not, create it
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs(); 
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                for (Customer c : customerList) {
                    bw.write(c.toCSV());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving customers database: " + e.getMessage());
        }
        try {
            File file = new File(BOOKINGS_FILE);
            
            // Check if the parent folder exists; if not, create it
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs(); 
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                for (Booking b : bookingList) {
                    bw.write(b.toCSV());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving bookings database: " + e.getMessage());
        }
        try {
            File file = new File(PAYMENTS_FILE);

            // Check if the parent folder exists; if not, create it
            if (file.getParentFile() != null && !file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                for (Payment p : paymentList) {
                    bw.write(p.toCSV());
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving payments database: " + e.getMessage());
        }
    }

    public Payment addPayment(String bookingId, double amount, Payment.PaymentMethod method) {
        String newId = "P-" + (100 + paymentList.size());
        Payment payment = new Payment(newId, bookingId, amount, method);
        paymentList.add(payment);
        saveData();
        return payment;
    }

    public Payment findPaymentById(String paymentId) {
        for (Payment p : paymentList) {
            if (p.getPaymentId().equalsIgnoreCase(paymentId)) {
                return p;
            }
        }
        return null;
    }

    public Payment findPaymentByBookingId(String bookingId) {
        for (Payment p : paymentList) {
            if (p.getBookingId().equalsIgnoreCase(bookingId)) {
                return p;
            }
        }
        return null;
    }

    public List<Payment> getAllPayments() {
        return new ArrayList<>(paymentList);
    }

    /**
     * Sorts vehicles by their natural ordering (baseRate) using Collections.sort()
     * This demonstrates the use of the generic sort method with Comparable
     */
    public List<Vehicle> getVehiclesSortedByRate() {
        List<Vehicle> sorted = new ArrayList<>(vehicleList);
        Collections.sort(sorted); // Uses Vehicle's compareTo (by baseRate)
        return sorted;
    }

    /**
     * Sorts vehicles by brand name using Collections.sort() with Comparator
     */
    public List<Vehicle> getVehiclesSortedByBrand() {
        List<Vehicle> sorted = new ArrayList<>(vehicleList);
        Collections.sort(sorted, Vehicle.byBrand);
        return sorted;
    }

    /**
     * Sorts vehicles by availability using Collections.sort() with Comparator
     */
    public List<Vehicle> getVehiclesSortedByAvailability() {
        List<Vehicle> sorted = new ArrayList<>(vehicleList);
        Collections.sort(sorted, Vehicle.byAvailability);
        return sorted;
    }

}
