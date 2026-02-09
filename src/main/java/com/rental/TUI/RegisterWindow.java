package com.rental.TUI;

import java.util.Arrays;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.gui2.BasicWindow;
import com.googlecode.lanterna.gui2.Borders;
import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.EmptySpace;
import com.googlecode.lanterna.gui2.GridLayout;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.MultiWindowTextGUI;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.TextBox;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;
import com.googlecode.lanterna.gui2.dialogs.MessageDialogButton;
import com.rental.manager.RentalSystem;

public class RegisterWindow {

    private final MultiWindowTextGUI gui;

    public RegisterWindow(MultiWindowTextGUI gui) {
        this.gui = gui;
    }

    public void show() {
        BasicWindow window = new BasicWindow();
        window.setHints(Arrays.asList(Window.Hint.CENTERED));

        Panel mainPanel = new Panel(new LinearLayout(Direction.VERTICAL));
        mainPanel.addComponent(new Label(" Create New Account ").setForegroundColor(TextColor.ANSI.CYAN_BRIGHT));

        Panel formPanel = new Panel(new GridLayout(2).setHorizontalSpacing(2));
        
        formPanel.addComponent(new Label("Name:"));
        TextBox nameBox = new TextBox(new TerminalSize(25, 1));
        formPanel.addComponent(nameBox);

        formPanel.addComponent(new Label("Phone:"));
        TextBox phoneBox = new TextBox(new TerminalSize(25, 1));
        formPanel.addComponent(phoneBox);

        formPanel.addComponent(new Label("Email:"));
        TextBox emailBox = new TextBox(new TerminalSize(25, 1));
        formPanel.addComponent(emailBox);

        formPanel.addComponent(new Label("Password:"));
        TextBox passBox = new TextBox(new TerminalSize(25, 1)).setMask('*');
        formPanel.addComponent(passBox);

        mainPanel.addComponent(formPanel.withBorder(Borders.singleLine("Details")));

        Panel btnPanel = new Panel(new GridLayout(2).setHorizontalSpacing(3));
        btnPanel.addComponent(new Button(" Sign Up ", () -> {
            try {
                RentalSystem.getInstance().addCustomer(nameBox.getText(), phoneBox.getText(), emailBox.getText(), passBox.getText());
                MessageDialog.showMessageDialog(gui, "Success", "Account created!\nPlease login.", MessageDialogButton.OK);
                window.close();
            } catch (Exception e) {
                MessageDialog.showMessageDialog(gui, "Error", e.getMessage(), MessageDialogButton.OK);
            }
        }));
        btnPanel.addComponent(new Button(" Cancel ", window::close));

        mainPanel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        mainPanel.addComponent(btnPanel);

        window.setComponent(mainPanel.withBorder(Borders.doubleLine("Register")));
        gui.addWindowAndWait(window);
    }
}