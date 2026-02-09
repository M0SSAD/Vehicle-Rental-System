package com.rental.TUI;

import java.util.Arrays;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.ActionListBox;
import com.googlecode.lanterna.gui2.BasicWindow;
import com.googlecode.lanterna.gui2.Borders;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.GridLayout;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.rental.manager.RentalSystem;
import com.rental.model.Bike;
import com.rental.model.Car;
import com.rental.model.Van;
import com.rental.model.Vehicle;

public class AdminVehicleForms {

    private final MultiWindowTextGUI gui;

    public AdminVehicleForms(MultiWindowTextGUI gui) {
        this.gui = gui;
    }

    // --- CAR ---
    public void showAddCar(ActionListBox refreshTarget) {
        showGenericForm("Add Car", (id, brand, model, rate, ins) -> {
            // Car specific fields
            String doorsStr = TextInputDialog( "Doors", "4");
            String acStr = TextInputDialog("Has AC (true/false)", "true");
            
            return new Car(id, brand, model, rate, ins, Integer.parseInt(doorsStr), Boolean.parseBoolean(acStr));
        }, refreshTarget);
    }

    // --- BIKE ---
    public void showAddBike(ActionListBox refreshTarget) {
        showGenericForm("Add Bike", (id, brand, model, rate, ins) -> {
            String cc = TextInputDialog("Engine CC", "600");
            String helmet = TextInputDialog("Helmet (true/false)", "true");
            String type = TextInputDialog("Type", "Sport");

            return new Bike(id, brand, model, rate, ins, Integer.parseInt(cc), Boolean.parseBoolean(helmet), type);
        }, refreshTarget);
    }

    // --- VAN ---
    public void showAddVan(ActionListBox refreshTarget) {
        showGenericForm("Add Van", (id, brand, model, rate, ins) -> {
            String cargo = TextInputDialog("Cargo Cap", "8.0");
            String seats = TextInputDialog("Seats", "3");
            String slide = TextInputDialog("Sliding Door (true/false)", "true");

            return new Van(id, brand, model, rate, ins, Double.parseDouble(cargo), Integer.parseInt(seats), Boolean.parseBoolean(slide));
        }, refreshTarget);
    }

    // Helper to avoid duplicate code for common fields
    private void showGenericForm(String title, VehicleFactory factory, ActionListBox list) {
        BasicWindow w = new BasicWindow(title);
        w.setHints(Arrays.asList(Window.Hint.CENTERED));
        
        Panel p = new Panel(new GridLayout(2));
        
        p.addComponent(new Label("ID:")); TextBox idB = new TextBox(new TerminalSize(15, 1)).setText("V-"); p.addComponent(idB);
        p.addComponent(new Label("Brand:")); TextBox brB = new TextBox(new TerminalSize(15, 1)); p.addComponent(brB);
        p.addComponent(new Label("Model:")); TextBox moB = new TextBox(new TerminalSize(15, 1)); p.addComponent(moB);
        p.addComponent(new Label("Rate:")); TextBox raB = new TextBox(new TerminalSize(15, 1)); p.addComponent(raB);
        p.addComponent(new Label("Ins %:")); TextBox inB = new TextBox(new TerminalSize(15, 1)).setText("10"); p.addComponent(inB);

        p.addComponent(new EmptySpace());
        p.addComponent(new Button(" Next > ", () -> {
            try {
                // Call the factory logic which asks for extra fields
                Vehicle v = factory.create(idB.getText(), brB.getText(), moB.getText(), Double.parseDouble(raB.getText()), Double.parseDouble(inB.getText()));
                RentalSystem.getInstance().addVehicle(v);
                MessageDialog.showMessageDialog(gui, "Success", "Added!", MessageDialogButton.OK);
                // Refresh the Dashboard list
                list.clearItems();
                for(Vehicle veh : RentalSystem.getInstance().getAllVehicles()) {
                    list.addItem(veh.getVehicleBrand() + " " + veh.getVehicleModel(), () -> {});
                }
                w.close();
            } catch (Exception e) {
                MessageDialog.showMessageDialog(gui, "Error", e.getMessage(), MessageDialogButton.OK);
            }
        }));
        
        p.addComponent(new Button(" Cancel ", w::close));
        w.setComponent(p.withBorder(Borders.doubleLine()));
        gui.addWindowAndWait(w);
    }

    private String TextInputDialog(String title, String initial) {
        return com.googlecode.lanterna.gui2.dialogs.TextInputDialog.showDialog(gui, title, "Value:", initial);
    }

    @FunctionalInterface
    interface VehicleFactory {
        Vehicle create(String id, String b, String m, double r, double i);
    }
}