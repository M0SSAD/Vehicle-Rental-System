package com.rental.view;

import com.rental.manager.RentalSystem;
import com.rental.model.Customer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    public Scene getScene(Stage primaryStage) {
        // 1. UI Controls
        Label titleLabel = new Label("🚗 Car Rental Login");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        TextField phoneField = new TextField(); // Renamed from idField
        phoneField.setPromptText("Enter Phone Number");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Enter Password");

        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;"); // Green button
        
        // NEW: Register Button
        Button registerButton = new Button("Create New Account");
        registerButton.setStyle("-fx-background-color: transparent; -fx-text-fill: blue; -fx-underline: true;");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red;");

        // 2. Login Logic
        loginButton.setOnAction(e -> {
            String phone = phoneField.getText().trim();
            String pass = passField.getText();

            try {
                RentalSystem system = RentalSystem.getInstance();
                Customer loggedInUser = system.login(phone, pass);
                errorLabel.setText("");
                
                // Success: Navigate to Dashboard (We will build this next!)
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText("Welcome, " + loggedInUser.getCustomerName());
                alert.setContentText("Redirecting to Dashboard...");
                alert.showAndWait();

                // SWITCH TO DASHBOARD
                DashboardView dashboard = new DashboardView(loggedInUser);
                primaryStage.setScene(dashboard.getScene(primaryStage));

            } catch (IllegalArgumentException ex) {
                errorLabel.setText(ex.getMessage());
            }
        });

        // 3. Navigation Logic (Switch to Register View)
        registerButton.setOnAction(e -> {
            RegisterView register = new RegisterView();
            primaryStage.setScene(register.getScene(primaryStage));
        });

        // 4. Layout
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(
            titleLabel, 
            new Separator(),
            new Label("Phone Number:"), phoneField, 
            new Label("Password:"), passField, 
            loginButton, 
            errorLabel,
            new Separator(),
            registerButton // Add the link at the bottom
        );

        return new Scene(layout, 400, 450);
    }
}