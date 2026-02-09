# Vehicle Rental System

A Java-based Object-Oriented application for managing vehicle rentals. This system allows users to browse, rent, and return various types of vehicles (Cars, Bikes, Vans) while Administrators manage the fleet and inventory.

The project demonstrates core OOP principles including **Inheritance**, **Polymorphism**, **Encapsulation**, and **Design Patterns** (Singleton).

---

## Features

### Customer Features
* **User Authentication:** Secure Login and Registration (Auto-generated IDs).
* **Browse Inventory:** View real-time availability and rates.
* **Smart Search:** Filter by Brand, Model, or Vehicle Type.
* **Rental Process:**
    * Rent vehicles with minute-precise tracking.
    * **Payment Simulation:** Pay via Credit Card, Cash, etc.
* **My History:** View past rental records.

### Admin Features
* **Fleet Management:** Add new Cars, Bikes, or Vans with specific attributes (e.g., Engine CC, Cargo Capacity).
* **Inventory Control:** Remove vehicles from the system (protected against removing currently rented cars).
* **Dashboard:** View total fleet status (Available/Rented).

### Technical Highlights
* **Data Persistence:** All data (Users, Vehicles, Bookings, Payments) is saved to **CSV files**.
* **Dual Interface:**
    1.  **GUI:** A modern interface built with **JavaFX**.
    2.  **TUI:** A retro-style terminal interface built with **Lanterna**.

---

## Built With
* **Language:** Java (JDK 21+)
* **Build Tool:** Maven
* **Libraries:**
    * JavaFX (GUI)
    * Lanterna (Terminal UI)
    * JUnit (Testing)

---

## How to Run

This project uses Maven. You can run either the Graphical Interface or the Terminal Interface.

### 1. Run the GUI (JavaFX)
The main graphical dashboard.
```bash
    mvn clean compile exec:java -Dexec.mainClass="com.rental.view.MainApp"
```
or 
```bash
    mvn clean compile exec:java "-Dexec.mainClass=com.rental.view.MainApp"
```
### 2. Run the TUI (Lanterna)
A retro, keyboard-navigated terminal interface.
```bash
    mvn clean compile exec:java -Dexec.mainClass="com.rental.TUI.LanternaApp"
```
or
```bash
    mvn clean compile exec:java "-Dexec.mainClass=com.rental.TUI.LanternaApp"
```
## System Architecture (UML)

The system is designed around a central RentalSystem that manages lists of Vehicle, Customer, and Booking objects.

```mermaid
classDiagram
    %% --- RELATIONSHIPS ---

    %% Inheritance (Is-A)
    Vehicle <|-- Car
    Vehicle <|-- Bike
    Vehicle <|-- Van
    
    %% Realization (Implements)
    Insurable <|.. Car
    Insurable <|.. Bike
    Insurable <|.. Van
    Comparable <|.. Vehicle

    %% Composition (Has-A / Ownership)
    RentalSystem "1" *-- "*" Vehicle : manages
    RentalSystem "1" *-- "*" Customer : manages
    RentalSystem "1" *-- "*" Booking : manages
    RentalSystem "1" *-- "*" Payment : manages

    %% Association
    Booking "1" --> "1" Customer : references
    Booking "1" --> "1" Vehicle : references
    Payment "1" --> "1" Booking : pays for

    %% Dependencies
    Payment ..> PaymentMethod
    Payment ..> PaymentStatus

    %% --- CLASSES ---

    class Insurable {
        <<Interface>>
        +double defaultInsurancePercentage
        +calculateInsuranceCost(days) double
        +getInsurancePercentage() double
    }

    class Comparable {
        <<Interface>>
        +compareTo(Object) int
    }

    class Vehicle {
        <<Abstract>>
        -String vehicleId
        -String brand
        -String vehicleModel
        -double baseRate
        -boolean isAvailable
        #Vehicle(id, brand, model, rate...)
        +calculateRentalCost(days)* double
        +displayDetails()* void
        +toCSV() String
        +compareTo(Vehicle) int
        +isAvailable() boolean
        +setAvailable(boolean)
    }

    class Car {
        -int doors
        -boolean hasAC
        -double insurancePercentage
        +Car(...)
        +calculateRentalCost(days) double
        +calculateInsuranceCost(days) double
        +getNumberOfDoors() int
    }

    class Bike {
        -int engineCC
        -boolean hasHelmetIncluded
        -String bikeType
        -double insurancePercentage
        +Bike(...)
        +calculateRentalCost(days) double
        +calculateInsuranceCost(days) double
        +getEngineCC() int
    }

    class Van {
        -double cargoCapacity
        -int passengerSeats
        -boolean hasSlidingDoor
        -double insurancePercentage
        +Van(...)
        +calculateRentalCost(days) double
        +calculateInsuranceCost(days) double
        +getCargoCapacity() double
    }

    class Customer {
        -String customerId
        -String name
        -String phoneNumber
        -String email
        -String passwordHash
        -List~String~ rentalHistory
        +validatePassword(pass) boolean
        +addRental(details)
        +getRentalHistory() List
        +toCSV() String
    }

    class Booking {
        -String bookingId
        -Customer customer
        -Vehicle vehicle
        -int days
        -double totalCost
        -LocalDateTime startDate
        -LocalDateTime endDate
        +toCSV() String
        +getStartDate() LocalDateTime
        +getEndDate() LocalDateTime
        +setEndDate(LocalDateTime)
    }

    class Payment {
        -String paymentId
        -String bookingId
        -double amount
        -PaymentMethod method
        -PaymentStatus status
        -LocalDateTime paymentDate
        +processPayment()
        +refundPayment()
        +failPayment()
        +toCSV() String
    }

    class PaymentMethod {
        <<Enumeration>>
        CASH
        CREDIT_CARD
        DEBIT_CARD
        BANK_TRANSFER
    }

    class PaymentStatus {
        <<Enumeration>>
        PENDING
        COMPLETED
        FAILED
        REFUNDED
    }

    class RentalSystem {
        <<Singleton>>
        -static RentalSystem instance
        -List~Vehicle~ vehicleList
        -List~Customer~ customerList
        -List~Booking~ bookingList
        -List~Payment~ paymentList
        -RentalSystem()
        +getInstance()$ RentalSystem
        +login(phone, pass) Customer
        +addCustomer(name, phone, email, pass) Customer
        +addVehicle(Vehicle)
        +removeVehicle(vehicleId)
        +rentVehicle(Booking, PaymentMethod)
        +returnVehicle(Vehicle, Customer)
        +addPayment(bookingId, amount, method) Payment
        +getReturnDate(vehicleId) LocalDateTime
        -saveData()
        -loadData()
    }
```
### OOP Concepts Applied:

RentalSystem ensures only one instance manages the data.

**Inheritance:** Car, Bike, and Van inherit from the abstract Vehicle class.

**Interface:** Insurable interface allows different insurance calculations for specific vehicle types.

**Polymorphism:** The system treats all vehicle types uniformly in the vehicleList but executes specific logic (like rental cost calculation) at runtime.
## GUI Architecture

The graphical interface is built programmatically using **JavaFX**. It follows a strict hierarchy where the **Stage** (Window) holds a **Scene**, which contains the **Root Layout**.

### 1. View Hierarchy
The application uses a tree structure for the UI components:

```mermaid
graph TD
    Stage["Stage<br/>(Window Frame)"]
    Scene["Scene<br/>(Content Canvas)"]
    Layout["BorderPane<br/>(Main Layout)"]

    Stage -- contains --> Scene
    Scene -- contains --> Layout

    style Stage fill:#f0f0f0,stroke:#333
    style Scene fill:#e1f5fe,stroke:#333
    style Layout fill:#fff3e0,stroke:#333
```

### 2. Dashboard Layout Strategy
The main `DashboardView` utilizes a **BorderPane** layout to organize controls dynamically:

* **TOP:** Holds the Welcome Message and Search Bar.
* **CENTER:** Holds the `TableView`, which automatically expands to fill available space.
* **BOTTOM:** Holds the Action Buttons (Rent, Return, History).

```mermaid
graph TD
    subgraph BorderPane_Layout [BorderPane Layout Map]
        direction TB
        Top["TOP REGION<br/>(Navigation & Search)"]
        Center["CENTER REGION<br/>(Vehicle Inventory Table - Expands)"]
        Bottom["BOTTOM REGION<br/>(Action Controls)"]
    end

    Top --- Center
    Center --- Bottom

    style Top fill:#bbdefb,stroke:#333
    style Center fill:#ffe0b2,stroke:#333
    style Bottom fill:#c8e6c9,stroke:#333
```
### 3. The Scene Graph

**Blue boxes** are Controls (the actual things you see and interact with).
```mermaid
graph TD
    %% --- STYLING ---
    classDef viewContainer fill:#e1f5fe,stroke:#0277bd,stroke-width:2px;
    classDef control fill:#ffffff,stroke:#0277bd,stroke-width:1px;
    classDef action fill:#c8e6c9,stroke:#2e7d32,stroke-width:2px;
    classDef backend fill:#fff9c4,stroke:#fbc02d,stroke-width:2px,stroke-dasharray: 5 5;
    classDef nav fill:#f8bbd0,stroke:#c2185b,stroke-width:2px;

    %% --- BACKEND SYSTEM ---
    System[("RentalSystem<br/>(Singleton Backend)")]:::backend

    %% --- MAIN APP ---
    subgraph MainApp [MainApp.java]
        Start((Start)):::nav
    end

    %% --- LOGIN VIEW ---
    subgraph LoginView [LoginView.java]
        direction TB
        L_Input["TextFields: Phone / Pass"]:::control
        L_Btn["Button: Login"]:::action
        L_RegLink["Button: Create Account"]:::nav
    end

    %% --- REGISTER VIEW ---
    subgraph RegisterView [RegisterView.java]
        direction TB
        R_Input["TextFields: Name / Phone / Email"]:::control
        R_Submit["Button: Sign Up"]:::action
        R_Back["Button: Back to Login"]:::nav
    end

    %% --- DASHBOARD VIEW ---
    subgraph DashboardView [DashboardView.java]
        direction TB
        D_Top["Top: Search Bar & Welcome"]:::control
        D_Table["Center: TableView List"]:::control
        
        subgraph UserActions [User Controls]
            D_Rent["Button: Rent"]:::action
            D_Pay["Dialog: Payment Gateway"]:::control
            D_Return["Button: Return"]:::action
        end
    end

    %% --- ADMIN PANEL (Only if Admin) ---
    subgraph AdminPanelView [AdminPanelView.java]
        direction TB
        A_Type["Combo: Select Type"]:::control
        A_Form["Dynamic Form Inputs"]:::control
        A_Add["Button: Add Vehicle"]:::action
        A_Rem["Button: Remove Vehicle"]:::action
    end

    %% ================= CONNECTIONS =================

    %% 1. Startup
    Start -- "1. setScene()" --> LoginView

    %% 2. Login Logic
    L_Btn -- "login(phone, pass)" --> System
    System -- "Returns Customer" --> L_Btn
    L_Btn -- "Success: setScene()" --> DashboardView
    L_RegLink -- "setScene()" --> RegisterView

    %% 3. Registration Logic
    R_Submit -- "addCustomer()" --> System
    R_Back -- "setScene()" --> LoginView

    %% 4. Dashboard Logic
    DashboardView -- "getAllVehicles()" --> System
    System -.->|Data| D_Table
    
    D_Rent --> D_Pay
    D_Pay -- "rentVehicle()" --> System
    D_Return -- "returnVehicle()" --> System

    %% 5. Admin Injection
    DashboardView -- "If User == ADMIN" --> AdminPanelView
    A_Add -- "addVehicle()" --> System
    A_Rem -- "removeVehicle()" --> System
    
    %% 6. Refresh Cycle
    A_Add -.->|Callback: Refresh Data| D_Table

    %% Apply Styles to Subgraphs
    class LoginView,RegisterView,DashboardView,AdminPanelView viewContainer;
```
## Project Structure

```terminal
src/main/java/com/rental
├── manager    # Logic Layer (RentalSystem.java)
├── model      # Data Layer (Vehicle, Customer, Booking, Payment)
├── view       # Presentation Layer (JavaFX Views)
└── TUI        # Terminal Interface (LanternaApp.java)
data/          # CSV Storage Files
```
## Authors

**Name**: Mossad ElMahgob - **Department**: Computer & Systems Engineering - **University**: Ain Shams University
**Name**: Omar Keshk - **Department**: Mechatronics Engineering - **University**: Ain Shams University

