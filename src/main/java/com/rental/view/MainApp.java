package com.rental.view;

import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create the Login View
        LoginView loginView = new LoginView();
        
        // Set the Scene
        primaryStage.setTitle("Car Rental System");
        primaryStage.setScene(loginView.getScene(primaryStage));
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}