package com.rental.view;

import com.rental.manager.RentalSystem;
import com.rental.model.Bike;
import com.rental.model.Car;
import com.rental.model.Van;
import com.rental.model.Vehicle;

import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class AdminPanelView {

    private final TableView<Vehicle> table; // Needed to know which car to remove
    private final Runnable refreshCallback; // A function to call to refresh the main screen

    public AdminPanelView(TableView<Vehicle> table, Runnable refreshCallback) {
        this.table = table;
        this.refreshCallback = refreshCallback;
    }

    public VBox getView() {
        // --- Row 1: Type Selection ---
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Car", "Bike", "Van");
        typeBox.setValue("Car");
        typeBox.setPrefWidth(100);

        Button removeButton = new Button("Remove Selected");
        removeButton.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white;");
        removeButton.setOnAction(e -> handleRemoveCar());

        // --- Row 2: Common Fields ---
        TextField brandField = new TextField(); brandField.setPromptText("Brand");
        TextField modelField = new TextField(); modelField.setPromptText("Model");
        TextField rateField = new TextField(); rateField.setPromptText("Rate");
        TextField insField = new TextField(); insField.setPromptText("Ins %");
        
        // --- Row 3: Dynamic Fields ---
        Label dynamicLabel1 = new Label("Doors:");
        TextField dynamicField1 = new TextField("4"); 
        
        Label dynamicLabel2 = new Label("Has AC:"); 
        CheckBox dynamicCheck = new CheckBox("Yes");
        dynamicCheck.setSelected(true);
        
        Label dynamicLabel3 = new Label(""); 
        TextField dynamicField3 = new TextField();
        dynamicField3.setVisible(false);

        // Logic to switch fields
        typeBox.setOnAction(e -> {
            String type = typeBox.getValue();
            if (type.equals("Car")) {
                dynamicLabel1.setText("Doors:"); dynamicField1.setText("4");
                dynamicLabel2.setText("Has AC:");
                dynamicLabel3.setText(""); dynamicField3.setVisible(false);
            } else if (type.equals("Bike")) {
                dynamicLabel1.setText("Engine CC:"); dynamicField1.setText("600");
                dynamicLabel2.setText("Helmet:");
                dynamicLabel3.setText("Type:"); dynamicField3.setVisible(true); dynamicField3.setPromptText("Sport");
            } else if (type.equals("Van")) {
                dynamicLabel1.setText("Cargo (m3):"); dynamicField1.setText("8.0");
                dynamicLabel2.setText("Slide Door:");
                dynamicLabel3.setText("Seats:"); dynamicField3.setVisible(true); dynamicField3.setPromptText("3");
            }
        });

        Button addButton = new Button("Add Vehicle");
        addButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        addButton.setOnAction(e -> {
            try {
                String brand = brandField.getText();
                String model = modelField.getText();
                double rate = Double.parseDouble(rateField.getText());
                double ins = insField.getText().isEmpty() ? 10.0 : Double.parseDouble(insField.getText());
                String id = "V-" + (100 + RentalSystem.getInstance().getAllVehicles().size());

                Vehicle v = null;
                String type = typeBox.getValue();
                
                if (type.equals("Car")) {
                    v = new Car(id, brand, model, rate, ins, Integer.parseInt(dynamicField1.getText()), dynamicCheck.isSelected());
                } else if (type.equals("Bike")) {
                    String bikeType = dynamicField3.getText().isEmpty() ? "Standard" : dynamicField3.getText();
                    v = new Bike(id, brand, model, rate, ins, Integer.parseInt(dynamicField1.getText()), dynamicCheck.isSelected(), bikeType);
                } else if (type.equals("Van")) {
                    v = new Van(id, brand, model, rate, ins, Double.parseDouble(dynamicField1.getText()), Integer.parseInt(dynamicField3.getText()), dynamicCheck.isSelected());
                }

                RentalSystem.getInstance().addVehicle(v);
                
                // CRITICAL: Call the callback to update the main Dashboard
                refreshCallback.run();
                
                showAlert("Success", type + " Added!");
                brandField.clear(); modelField.clear(); rateField.clear();

            } catch (Exception ex) {
                showAlert("Error", "Invalid Input: " + ex.getMessage());
            }
        });

        // Layout
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10); grid.setPadding(new Insets(10));
        
        grid.add(new Label("Type:"), 0, 0); grid.add(typeBox, 1, 0);
        grid.add(new Separator(), 0, 1, 4, 1);
        
        grid.add(new Label("Brand:"), 0, 2); grid.add(brandField, 1, 2);
        grid.add(new Label("Model:"), 2, 2); grid.add(modelField, 3, 2);
        
        grid.add(new Label("Rate:"), 0, 3); grid.add(rateField, 1, 3);
        grid.add(new Label("Ins %:"), 2, 3); grid.add(insField, 3, 3);
        
        grid.add(dynamicLabel1, 0, 4); grid.add(dynamicField1, 1, 4);
        grid.add(dynamicLabel2, 2, 4); grid.add(dynamicCheck, 3, 4);
        grid.add(dynamicLabel3, 4, 4); grid.add(dynamicField3, 5, 4);

        grid.add(addButton, 0, 5);
        grid.add(removeButton, 5, 0); 

        return new VBox(grid);
    }

    private void handleRemoveCar() {
        Vehicle selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select a vehicle from the table to remove.");
            return;
        }
        try {
            RentalSystem.getInstance().removeVehicle(selected.getVehicleId());
            refreshCallback.run(); // Update the main table
        } catch (Exception e) {
            showAlert("Error", e.getMessage());
        }
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}