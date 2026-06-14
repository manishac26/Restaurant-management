package com.restaurant;

import com.formdev.flatlaf.FlatLightLaf;
import com.restaurant.ui.login.LoginFrame;

import javax.swing.*;

/**
 * Entry point for the Restaurant Management System.
 * Initializes the Look and Feel and launches the Login screen.
 */
public class Main {
    public static void main(String[] args) {
        // Initialize modern Look and Feel
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf. Falling back to default.");
        }

        // Launch Application
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
