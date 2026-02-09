package com.rental.TUI;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.googlecode.lanterna.gui2.dialogs.TextInputDialog;
import com.rental.manager.RentalSystem;
import com.rental.model.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicReference;

public class DashboardWindow {

    private final MultiWindowTextGUI gui;
    private final Customer currentUser;
    private final RentalSystem system;

    public DashboardWindow(MultiWindowTextGUI gui, Customer user) {
        this.gui = gui;
        this.currentUser = user;
        this.system = RentalSystem.getInstance();
    }

    public void show() {
        BasicWindow window = new BasicWindow();
        window.setHints(Arrays.asList(Window.Hint.CENTERED, Window.Hint.EXPANDED));

        Panel mainPanel = new Panel(new LinearLayout(Direction.VERTICAL));

        // --- Header ---
        String role = "ADMIN".equals(currentUser.getCustomerId()) ? "Administrator" : "Customer";
        Panel header = new Panel(new LinearLayout(Direction.HORIZONTAL));
        header.addComponent(new Label(" Welcome, " + currentUser.getCustomerName()).setForegroundColor(TextColor.ANSI.CYAN_BRIGHT));
        header.addComponent(new Label(" [" + role + "] ").setForegroundColor(TextColor.ANSI.YELLOW));
        mainPanel.addComponent(header);
        mainPanel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        // --- Content (List + Actions) ---
        Panel content = new Panel(new LinearLayout(Direction.HORIZONTAL));

        // List
        ActionListBox list = new ActionListBox(new TerminalSize(50, 15));
        refreshList(list);
        content.addComponent(list.withBorder(Borders.doubleLine("Fleet Inventory")));

        // Actions
        Panel actions = new Panel(new LinearLayout(Direction.VERTICAL));
        actions.addComponent(new Button(" Refresh List ", () -> refreshList(list)));
        actions.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        if ("ADMIN".equals(currentUser.getCustomerId())) {
            // Admin Actions
            actions.addComponent(new Label("--- Manage ---").setForegroundColor(TextColor.ANSI.RED));
            actions.addComponent(new Button(" Add Car ", () -> new AdminVehicleForms(gui).showAddCar(list)));
            actions.addComponent(new Button(" Add Bike ", () -> new AdminVehicleForms(gui).showAddBike(list)));
            actions.addComponent(new Button(" Add Van ", () -> new AdminVehicleForms(gui).showAddVan(list)));
            actions.addComponent(new Button(" Remove ", () -> handleRemove(list)));
        } else {
            // User Actions
            actions.addComponent(new Label("--- Rental ---").setForegroundColor(TextColor.ANSI.GREEN));
            actions.addComponent(new Button(" Rent Vehicle ", () -> handleRent(list)));
            actions.addComponent(new Button(" Return Vehicle ", () -> handleReturn(list)));
            actions.addComponent(new EmptySpace(new TerminalSize(0, 1)));
            actions.addComponent(new Button(" My History ", this::showHistory));
        }

        actions.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        actions.addComponent(new Button(" Logout ", () -> {
            window.close();
            new LoginWindow(gui).show();
        }));

        content.addComponent(actions.withBorder(Borders.singleLine("Actions")));
        mainPanel.addComponent(content);

        // Footer
        mainPanel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        mainPanel.addComponent(new Label(" Tab to navigate | Enter to select ").setForegroundColor(TextColor.ANSI.BLACK_BRIGHT));

        window.setComponent(mainPanel.withBorder(Borders.doubleLine("Dashboard")));
        gui.addWindowAndWait(window);
    }

    // --- LOGIC METHODS ---

    private void refreshList(ActionListBox list) {
        list.clearItems();
        if (system.getAllVehicles().isEmpty()) list.addItem(" (Empty) ", () -> {});

        for (Vehicle v : system.getAllVehicles()) {
            String status = v.isAvailable() ? "AVAILABLE" : "RENTED";
            String color = v.isAvailable() ? "+" : "-"; // Simple indicator
            String txt = String.format("%s [%s] %-10s $%.0f %s", color, v.getVehicleId(), v.getVehicleBrand(), v.getBaseRate(), status);
            list.addItem(txt, () -> showDetails(v));
        }
    }

    private void showDetails(Vehicle v) {
        String details = String.format("ID: %s\nModel: %s\nRate: $%.2f\nStatus: %s", 
            v.getVehicleId(), v.getVehicleModel(), v.getBaseRate(), v.isAvailable() ? "Available" : "Rented");
        MessageDialog.showMessageDialog(gui, "Vehicle Details", details, MessageDialogButton.OK);
    }

    private void handleRent(ActionListBox list) {
        String vid = TextInputDialog.showDialog(gui, "Rent", "Enter Vehicle ID:", "");
        if(vid == null) return;

        try {
            Vehicle v = system.findVehicleById(vid);
            if(v == null || !v.isAvailable()) throw new IllegalArgumentException("Unavailable or not found.");

            String dStr = TextInputDialog.showDialog(gui, "Duration", "Days:", "1");
            int days = Integer.parseInt(dStr);
            if(days <= 0) throw new IllegalArgumentException("Days must be positive.");

            double cost = v.calculateRentalCost(days);
            if(v instanceof Insurable) cost += ((Insurable)v).calculateInsuranceCost(days);

            // Create Booking
            LocalDateTime now = LocalDateTime.now();
            Booking b = new Booking("B-" + System.currentTimeMillis(), currentUser, v, days, cost, now, now.plusDays(days));

            // Select Payment
            Payment.PaymentMethod method = showPaymentWindow(cost);
            if(method != null) {
                system.rentVehicle(b, method);
                MessageDialog.showMessageDialog(gui, "Success", "Rented for $" + cost, MessageDialogButton.OK);
                refreshList(list);
            }
        } catch (Exception e) {
            MessageDialog.showMessageDialog(gui, "Error", e.getMessage(), MessageDialogButton.OK);
        }
    }

    private Payment.PaymentMethod showPaymentWindow(double cost) {
        AtomicReference<Payment.PaymentMethod> selected = new AtomicReference<>();
        BasicWindow w = new BasicWindow("Payment Gateway");
        w.setHints(Arrays.asList(Window.Hint.CENTERED));
        
        Panel p = new Panel(new GridLayout(1));
        p.addComponent(new Label("Total: $" + cost).setForegroundColor(TextColor.ANSI.GREEN_BRIGHT));
        ComboBox<Payment.PaymentMethod> box = new ComboBox<>(Payment.PaymentMethod.values());
        p.addComponent(box);
        p.addComponent(new Button(" Pay ", () -> {
            selected.set(box.getSelectedItem());
            w.close();
        }));
        
        w.setComponent(p.withBorder(Borders.doubleLine()));
        gui.addWindowAndWait(w);
        return selected.get();
    }

    private void handleReturn(ActionListBox list) {
        String vid = TextInputDialog.showDialog(gui, "Return", "Vehicle ID:", "");
        if(vid != null) {
            try {
                system.returnVehicle(system.findVehicleById(vid), currentUser);
                MessageDialog.showMessageDialog(gui, "Success", "Returned.", MessageDialogButton.OK);
                refreshList(list);
            } catch (Exception e) {
                MessageDialog.showMessageDialog(gui, "Error", e.getMessage(), MessageDialogButton.OK);
            }
        }
    }
    
    private void handleRemove(ActionListBox list) {
        String vid = TextInputDialog.showDialog(gui, "Remove", "Vehicle ID:", "");
        if(vid != null) {
            try {
                system.removeVehicle(vid);
                MessageDialog.showMessageDialog(gui, "Success", "Removed.", MessageDialogButton.OK);
                refreshList(list);
            } catch (Exception e) {
                MessageDialog.showMessageDialog(gui, "Error", e.getMessage(), MessageDialogButton.OK);
            }
        }
    }

    private void showHistory() {
        StringBuilder sb = new StringBuilder();
        for(String s : currentUser.getRentalHistory()) sb.append("- ").append(s).append("\n");
        MessageDialog.showMessageDialog(gui, "History", sb.length() > 0 ? sb.toString() : "No History", MessageDialogButton.OK);
    }
}