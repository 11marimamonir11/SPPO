package client;

import client.gui.AuthWindow;

import javax.swing.*;

public class GuiMain {
    public static void main(String[] args) {
        try {
            // Set look and feel to System Native
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            try {
                UDPClient client = new UDPClient("localhost", 8080);
                AuthWindow auth = new AuthWindow(client);
                auth.setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Critical launch failure: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
