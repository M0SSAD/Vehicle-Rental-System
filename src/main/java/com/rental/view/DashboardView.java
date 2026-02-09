package com.rental.view;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import com.rental.manager.RentalSystem;
import com.rental.model.Booking;
import com.rental.model.Customer;
import com.rental.model.Insurable;
import com.rental.model.Payment;
import com.rental.model.Vehicle;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class DashboardView {

    private final Customer currentUser;
    private final boolean isAdmin; 
    private TableView<Vehicle> table;
    private ObservableList<Vehicle> masterData = FXCollections.observableArrayList();

    public DashboardView(Customer user) {
        this.currentUser = user;
        this.isAdmin = "ADMIN".equals(user.getCustomerId());
    }

    public Scene getScene(Stage primaryStage) {
        // --- Top Bar ---
        String roleTitle = isAdmin ? " (Administrator)" : "";
        Label welcomeLabel = new Label("Welcome, " + currentUser.getCustomerName() + roleTitle);
        welcomeLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> primaryStage.setScene(new LoginView().getScene(primaryStage)));

        HBox topBar = new HBox(welcomeLabel, spacer, logoutButton);
        topBar.setSpacing(10);
        topBar.setPadding(new Insets(10));
        topBar.setStyle("-fx-background-color: #f0f0f0; border-bottom: 1px solid #ccc;");

        // --- Search Bar ---
        TextField searchField = new TextField();
        searchField.setPromptText("Search by Brand, Model or Type...");
        searchField.setPrefWidth(300);

        HBox searchContainer = new HBox(searchField);
        searchContainer.setPadding(new Insets(10));

        // --- Table ---
        table = new TableView<>();
        setupTableColumns(); 
        
        // --- Search Logic ---
        refreshMasterData();
        FilteredList<Vehicle> filteredData = new FilteredList<>(masterData, p -> true);
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(vehicle -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lower = newValue.toLowerCase();
                return vehicle.getVehicleBrand().toLowerCase().contains(lower) 
                    || vehicle.getVehicleModel().toLowerCase().contains(lower)
                    || vehicle.getClass().getSimpleName().toLowerCase().contains(lower);
            });
        });
        SortedList<Vehicle> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(sortedData);

        // --- Bottom Controls ---
        VBox bottomBar;
        if (isAdmin) {
            // NEW: Use the separate AdminPanelView class
            // We pass 'table' so it can handle removal
            // We pass 'this::refreshMasterData' so it can refresh THIS dashboard
            AdminPanelView adminPanel = new AdminPanelView(table, this::refreshMasterData);
            bottomBar = adminPanel.getView();
        } else {
            bottomBar = createUserControls();
        }

        // --- Layout ---
        BorderPane layout = new BorderPane();
        layout.setTop(new VBox(topBar, searchContainer));
        layout.setCenter(table);
        layout.setBottom(bottomBar);

        return new Scene(layout, 1000, 650);
    }

    // --- TABLE SETUP ---
    private void setupTableColumns() {
         TableColumn<Vehicle, String> typeCol = new TableColumn<>("Type");
         typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClass().getSimpleName()));

         TableColumn<Vehicle, String> brandCol = new TableColumn<>("Brand");
         brandCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVehicleBrand()));
         
         TableColumn<Vehicle, String> modelCol = new TableColumn<>("Model");
         modelCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getVehicleModel()));
         
         TableColumn<Vehicle, String> rateCol = new TableColumn<>("Daily Rate");
         rateCol.setCellValueFactory(data -> new SimpleStringProperty(String.format("$%.2f", data.getValue().getBaseRate())));
         
         TableColumn<Vehicle, String> insCol = new TableColumn<>("Insurance");
         insCol.setCellValueFactory(data -> {
            Vehicle v = data.getValue();
            if (v instanceof Insurable) {
                return new SimpleStringProperty(((Insurable) v).getInsurancePercentage() + "%");
            }
            return new SimpleStringProperty("N/A");
         });

        TableColumn<Vehicle, String> statusCol = new TableColumn<>("Availability");
        statusCol.setCellValueFactory(data -> {
            Vehicle v = data.getValue();
            if (v.isAvailable()) return new SimpleStringProperty("Available");
            
            LocalDateTime date = RentalSystem.getInstance().getReturnDate(v.getVehicleId());
            if (date != null) {
                LocalDateTime now = LocalDateTime.now();
                long days = ChronoUnit.DAYS.between(now, date);
                long hours = ChronoUnit.HOURS.between(now, date);
                long minutes = ChronoUnit.MINUTES.between(now, date);

                if (days > 1) return new SimpleStringProperty("In " + days + " Days");
                if (hours > 1) return new SimpleStringProperty("In " + hours + " Hours");
                if (minutes > 0) return new SimpleStringProperty("In " + minutes + " Mins");
                return new SimpleStringProperty("Due Now");
            }
            return new SimpleStringProperty("Rented");
        });

         statusCol.setCellFactory(column -> new TableCell<Vehicle, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.contains("Available")) {
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #d32f2f; -fx-font-weight: bold;"); 
                    }
                }
            }
        });

         table.getColumns().addAll(typeCol, brandCol, modelCol, rateCol, insCol, statusCol);
    }

    // --- USER CONTROLS ---
    private VBox createUserControls() {
        Button rentButton = new Button("Rent Selected");
        rentButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        rentButton.setOnAction(e -> handleRentAction());

        Button returnButton = new Button("Return Car");
        returnButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        returnButton.setOnAction(e -> handleReturnAction());

        Button historyButton = new Button("My History");
        historyButton.setStyle("-fx-background-color: #9C27B0; -fx-text-fill: white;");
        historyButton.setOnAction(e -> handleHistoryAction());

        HBox controls = new HBox(10, rentButton, returnButton, new Separator(), historyButton);
        controls.setPadding(new Insets(10));
        controls.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        
        return new VBox(controls);
    }

    private void handleRentAction() {
        Vehicle selectedVehicle = table.getSelectionModel().getSelectedItem();

        if (selectedVehicle == null) { showAlert("Error", "Please select a vehicle."); return; }
        if (!selectedVehicle.isAvailable()) { showAlert("Unavailable", "This vehicle is currently rented."); return; }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Rent Vehicle");
        dialog.setHeaderText("Renting: " + selectedVehicle.getVehicleBrand());
        dialog.setContentText("Enter number of days:");

        dialog.showAndWait().ifPresent(daysString -> {
            try {
                int days = Integer.parseInt(daysString);
                if(days <= 0) throw new NumberFormatException();

                String bookingId = "B-" + System.currentTimeMillis();
                LocalDateTime start = LocalDateTime.now(); 
                LocalDateTime end = start.plusDays(days);  
                                
                double cost = selectedVehicle.calculateRentalCost(days);
                if (selectedVehicle instanceof Insurable) {
                    cost += ((Insurable) selectedVehicle).calculateInsuranceCost(days);
                }

                Booking newBooking = new Booking(bookingId, currentUser, selectedVehicle, days, cost, start, end);
                Payment.PaymentMethod method = showPaymentDialog(cost);
                
                if (method != null) {
                    RentalSystem.getInstance().rentVehicle(newBooking, method);
                    showAlert("Success", "Payment Approved!\nRented for $" + String.format("%.2f", cost));
                    refreshMasterData(); 
                }

            } catch (NumberFormatException e) {
                showAlert("Error", "Days must be a positive number.");
            } catch (Exception e) {
                showAlert("Error", "Rental failed: " + e.getMessage());
            }
        });
    }
    
    private Payment.PaymentMethod showPaymentDialog(double amount) {
        ChoiceDialog<Payment.PaymentMethod> dialog = new ChoiceDialog<>(
            Payment.PaymentMethod.CREDIT_CARD, 
            Payment.PaymentMethod.values()
        );
        dialog.setTitle("Payment Gateway");
        dialog.setHeaderText("Total Amount Due: $" + String.format("%.2f", amount));
        dialog.setContentText("Select Payment Method:");

        Optional<Payment.PaymentMethod> result = dialog.showAndWait();
        return result.orElse(null);
    }

    private void handleReturnAction() {
        Vehicle selectedVehicle = table.getSelectionModel().getSelectedItem();
        if (selectedVehicle == null) { showAlert("Error", "Please select a vehicle."); return; }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, 
            "Return " + selectedVehicle.getVehicleBrand() + "?", ButtonType.YES, ButtonType.NO);
            
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                try {
                    RentalSystem.getInstance().returnVehicle(selectedVehicle, currentUser);
                    showAlert("Success", "Vehicle returned successfully.");
                    refreshMasterData(); 
                } catch (Exception e) {
                    showAlert("Error", e.getMessage());
                }
            }
        });
    }

    private void handleHistoryAction() {
        if (currentUser.getRentalHistory().isEmpty()) { showAlert("History", "You have no rental history."); return; }

        ListView<String> list = new ListView<>();
        list.setItems(FXCollections.observableArrayList(currentUser.getRentalHistory()));
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("My Rental History");
        alert.setHeaderText("Your Past Rentals");
        alert.getDialogPane().setContent(list);
        alert.showAndWait();
    }

    // Refresh Logic (Can be called by AdminPanel)
    private void refreshMasterData() {
        masterData.setAll(RentalSystem.getInstance().getAllVehicles());
    }
    
    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}