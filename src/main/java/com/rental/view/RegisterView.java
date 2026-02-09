package com.rental.view;

import com.rental.manager.RentalSystem;
import com.rental.model.Customer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class RegisterView {

    public Scene getScene(Stage primaryStage) {
        // 1. Title
        Label titleLabel = new Label("📝 Create New Account");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        // 2. Input Fields
        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number (11 digits)");

        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Password (4+ chars)");

        // 3. Action Buttons
        Button registerButton = new Button("Sign Up");
        Button backButton = new Button("Back to Login");
        Label statusLabel = new Label();
        statusLabel.setWrapText(true);

        // 4. Register Logic
        registerButton.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                String phone = phoneField.getText().trim();
                String email = emailField.getText().trim();
                String pass = passField.getText();
                
                // Call Backend
                Customer newCustomer = RentalSystem.getInstance().addCustomer(name, phone, email, pass);

                statusLabel.setStyle("-fx-text-fill: green;");
                statusLabel.setText("Success! Account Created. ID: " + newCustomer.getCustomerId());
                
                nameField.clear(); phoneField.clear(); emailField.clear(); passField.clear();

            } catch (IllegalArgumentException ex) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText(ex.getMessage());
            } catch (Exception ex) {
                statusLabel.setStyle("-fx-text-fill: red;");
                statusLabel.setText("Error: " + ex.getMessage());
            }
        });

        // 5. Navigation Logic
        backButton.setOnAction(e -> {
            LoginView login = new LoginView();
            primaryStage.setScene(login.getScene(primaryStage));
        });

        // 6. Layout
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(
            titleLabel, 
            new Label("Name:"), nameField, 
            new Label("Phone:"), phoneField,
            new Label("Email:"), emailField,
            new Label("Password:"), passField,
            new Separator(),
            registerButton, 
            backButton,
            statusLabel
        );

        return new Scene(layout, 400, 550);
    }
}