package client.gui;

import client.UDPClient;
import common.network.Request;
import common.network.Response;

import javax.swing.*;
import java.awt.*;
import java.util.Locale;
import java.util.ResourceBundle;

public class AuthWindow extends JFrame {
    private final UDPClient client;

    private final JTextField userField = new JTextField(15);
    private final JPasswordField passField = new JPasswordField(15);
    private final JButton submitBtn = new JButton();
    private final JComboBox<String> langCombo = new JComboBox<>(new String[]{
            "English (Canada)",
            "Русский (Russian)",
            "Türkçe (Turkish)",
            "Dansk (Danish)"
    });

    private ResourceBundle bundle;
    private Locale currentLocale;

    public AuthWindow(UDPClient client) {
        this.client = client;
        this.currentLocale = new Locale("en", "CA");
        this.bundle = ResourceBundle.getBundle("client.gui.Resources", currentLocale);

        setTitle(bundle.getString("auth_title"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        form.add(new JLabel(bundle.getString("username") + ":"));
        form.add(userField);
        form.add(new JLabel(bundle.getString("password") + ":"));
        form.add(passField);
        form.add(new JLabel("Language:"));
        form.add(langCombo);

        submitBtn.setText(bundle.getString("login_btn"));

        add(form, BorderLayout.CENTER);
        add(submitBtn, BorderLayout.SOUTH);

        langCombo.addActionListener(e -> {
            String selected = (String) langCombo.getSelectedItem();
            if ("Русский (Russian)".equals(selected)) {
                currentLocale = new Locale("ru");
            } else if ("Türkçe (Turkish)".equals(selected)) {
                currentLocale = new Locale("tr");
            } else if ("Dansk (Danish)".equals(selected)) {
                currentLocale = new Locale("da");
            } else {
                currentLocale = new Locale("en", "CA");
            }
            bundle = ResourceBundle.getBundle("client.gui.Resources", currentLocale);
            applyLocalization();
        });

        submitBtn.addActionListener(e -> triggerAuth());

        applyLocalization();
        pack();
        setLocationRelativeTo(null);
    }

    private void applyLocalization() {
        setTitle(bundle.getString("auth_title"));
        submitBtn.setText(bundle.getString("login_btn"));
    }

    private void triggerAuth() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, bundle.getString("invalid_fields"), bundle.getString("error"), JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Send dummy verification Request (Ping Server Database validation schema)
        Request authCheck = new Request("info", "", null, username, password);
        new SwingWorker<Response, Void>() {
            @Override
            protected Response doInBackground() {
                return client.sendAndReceive(authCheck);
            }

            @Override
            protected void done() {
                try {
                    Response res = get();
                    if (res != null && !res.message().contains("Authentication failed")) {
                        // Open main application upon authenticated response
                        SwingUtilities.invokeLater(() -> {
                            new MainWindow(client, username, password).setVisible(true);
                            AuthWindow.this.dispose();
                        });
                    } else {
                        JOptionPane.showMessageDialog(AuthWindow.this, res != null ? res.message() : "Network error", bundle.getString("error"), JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AuthWindow.this, "Authentication check failed.", bundle.getString("error"), JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}
