package com.example.expensetracker;

import com.example.expensetracker.dao.TransactionDao;
import com.example.expensetracker.ui.MainDashboard;

import javax.swing.*;

/**
 * Application entry point. Initializes DB and starts the Swing UI.
 */
public class Main {
    public static void main(String[] args) {
        // Ensure DB and table exist before UI load
        try {
            TransactionDao.createTableIfNotExists();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Failed to initialize database:\n" + e.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // Launch Swing UI on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                // Use system look and feel where possible for native feel on Windows
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new MainDashboard().setVisible(true);
        });
    }
}