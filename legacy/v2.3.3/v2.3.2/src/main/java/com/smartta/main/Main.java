package com.smartta.main;

import com.smartta.view.LoginFrame;
import com.smartta.view.UITheme;

import javax.swing.*;

/**
 * Main class for the SmartTA Recruitment System.
 */
public class Main {
    /**
     * Main method to start the application.
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        // Apply global blue theme
        UITheme.applyGlobalLAF();
        // Launch the login frame
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginFrame();
            }
        });
    }
}