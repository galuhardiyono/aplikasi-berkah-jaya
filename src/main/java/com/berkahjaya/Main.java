package com.berkahjaya;

import com.berkahjaya.ui.FormLogin;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        // Setup Modern UI Theme (FlatLaf)
        try {
            // Global styling for modern look
            UIManager.put( "Button.arc", 12 );
            UIManager.put( "Component.arc", 12 );
            UIManager.put( "ProgressBar.arc", 12 );
            UIManager.put( "TextComponent.arc", 12 );
            
            // Set accent color (optional, e.g., a nice blue)
            UIManager.put( "Component.focusWidth", 1 );
            UIManager.put( "ScrollBar.showButtons", false );
            UIManager.put( "ScrollBar.thumbArc", 999 );
            UIManager.put( "ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2) );
            
            UIManager.setLookAndFeel(new com.formdev.flatlaf.themes.FlatMacLightLaf());
        } catch (Exception ex) {
            System.err.println("Failed to initialize LaF");
        }

        // Jalankan Form Login di Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            FormLogin form = new FormLogin();
            form.setVisible(true);
        });
    }
}
