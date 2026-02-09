package com.rental.TUI;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.rental.manager.RentalSystem;
import com.rental.model.Customer;

import java.util.Arrays;

public class LoginWindow {

    private final MultiWindowTextGUI gui;

    public LoginWindow(MultiWindowTextGUI gui) {
        this.gui = gui;
    }

    public void show() {
        BasicWindow window = new BasicWindow();
        window.setHints(Arrays.asList(Window.Hint.CENTERED));

        Panel mainPanel = new Panel();
        mainPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));

        // --- Header ---
        Panel headerPanel = new Panel();
        headerPanel.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        headerPanel.addComponent(new Label("   VEHICLE RENTAL SYSTEM").setForegroundColor(TextColor.ANSI.YELLOW));
        headerPanel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        mainPanel.addComponent(headerPanel);

        // --- Form ---
        Panel formPanel = new Panel(new GridLayout(2).setHorizontalSpacing(2));
        formPanel.addComponent(new Label("Phone:"));
        TextBox phoneBox = new TextBox(new TerminalSize(20, 1));
        formPanel.addComponent(phoneBox);

        formPanel.addComponent(new Label("Password:"));
        TextBox passBox = new TextBox(new TerminalSize(20, 1)).setMask('*');
        formPanel.addComponent(passBox);
        
        mainPanel.addComponent(formPanel.withBorder(Borders.singleLine("Login")));

        // --- Buttons ---
        Panel btnPanel = new Panel(new GridLayout(2).setHorizontalSpacing(3));
        
        Button loginBtn = new Button(" Login ", () -> {
            try {
                Customer user = RentalSystem.getInstance().login(phoneBox.getText(), passBox.getText());
                window.close();
                // LAUNCH DASHBOARD
                new DashboardWindow(gui, user).show();
            } catch (Exception e) {
                MessageDialog.showMessageDialog(gui, "Error", e.getMessage(), MessageDialogButton.OK);
            }
        });
        btnPanel.addComponent(loginBtn);

        Button regBtn = new Button(" Register ", () -> new RegisterWindow(gui).show());
        btnPanel.addComponent(regBtn);

        mainPanel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        mainPanel.addComponent(btnPanel);
        
        mainPanel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        mainPanel.addComponent(new Label("Admin: admin / admin123").setForegroundColor(TextColor.ANSI.BLACK_BRIGHT));

        window.setComponent(mainPanel.withBorder(Borders.doubleLine("Welcome")));
        gui.addWindowAndWait(window);
    }
}