package client.gui;

import client.UDPClient;
import common.model.HumanBeing;
import common.network.Request;
import common.network.Response;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

public class MainWindow extends JFrame {
    private final UDPClient client;
    private final String username;
    private final String password;

    private ResourceBundle bundle;
    private Locale currentLocale;

    private final HumanTableModel tableModel;
    private final VisualizationPanel visualPanel;

    private final JLabel userLabel = new JLabel();
    private final JComboBox<String> langCombo = new JComboBox<>(new String[]{
            "English (Canada)",
            "Русский (Russian)",
            "Türkçe (Turkish)",
            "Dansk (Danish)"
    });
    private final JTextField filterField = new JTextField(15);

    // Left Control Actions Panel
    private final JButton btnAdd = new JButton();
    private final JButton btnEdit = new JButton();
    private final JButton btnRemove = new JButton();
    private final JButton btnClear = new JButton();
    private final JButton btnInfo = new JButton();
    private final JButton btnScript = new JButton();
    private final JButton btnAddMin = new JButton();
    private final JButton btnRemoveGreater = new JButton();
    private final JButton btnFilterSpeed = new JButton();
    private final JButton btnDescending = new JButton();

    private final JTabbedPane tabbedPane = new JTabbedPane();

    public MainWindow(UDPClient client, String username, String password) {
        this.client = client;
        this.username = username;
        this.password = password;

        this.currentLocale = new Locale("en", "CA");
        this.bundle = ResourceBundle.getBundle("client.gui.Resources", currentLocale);

        this.tableModel = new HumanTableModel(bundle, currentLocale);
        this.visualPanel = new VisualizationPanel();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLayout(new BorderLayout());

        // Header Panel Configuration
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        userPanel.add(userLabel);

        JPanel langPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        langPanel.add(new JLabel("Language / Язык: "));
        langPanel.add(langCombo);
        topPanel.add(userPanel, BorderLayout.WEST);
        topPanel.add(langPanel, BorderLayout.EAST);

        // Sidebar Actions Control Layout
        JPanel controlPanel = new JPanel(new GridLayout(10, 1, 5, 5));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        controlPanel.add(btnAdd);
        controlPanel.add(btnEdit);
        controlPanel.add(btnRemove);
        controlPanel.add(btnClear);
        controlPanel.add(btnInfo);
        controlPanel.add(btnScript);
        controlPanel.add(btnAddMin);
        controlPanel.add(btnRemoveGreater);
        controlPanel.add(btnFilterSpeed);
        controlPanel.add(btnDescending);

        // Center Panel Setup containing Table and Visualization Tabs
        JPanel centerPanel = new JPanel(new BorderLayout());
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.add(new JLabel("Filter: "));
        filterPanel.add(filterField);
        centerPanel.add(filterPanel, BorderLayout.NORTH);

        JTable table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);

        tabbedPane.addTab("Table", scrollPane);
        tabbedPane.addTab("Visual", visualPanel);
        centerPanel.add(tabbedPane, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(controlPanel, BorderLayout.WEST);
        add(centerPanel, BorderLayout.CENTER);

        // Dynamic Language Selection Switcher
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

        tabbedPane.addChangeListener(e -> {
            // If the selected index is 1 (the Visualization tab)
            if (tabbedPane.getSelectedIndex() == 1) {
                visualPanel.triggerEntryAnimation(); // Restart entry pop-in animation
            }
        });

        // Live Table Columns Header Click Listener for Sorting Integration
        table.getTableHeader().addMouseListener(new MouseAdapter() {
            private int colClickCount = 0;
            private int lastCol = -1;

            @Override
            public void mouseClicked(MouseEvent e) {
                int col = table.columnAtPoint(e.getPoint());
                if (col == lastCol) {
                    colClickCount++;
                } else {
                    colClickCount = 0;
                    lastCol = col;
                }
                boolean ascending = (colClickCount % 2 == 0);
                tableModel.setSort(col, ascending);
            }
        });

        // Auto Filtering as you Type
        filterField.addCaretListener(e -> tableModel.setFilter(filterField.getText()));

        // Double Click Table Row to Edit HumanBeing Directly
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        editSelected(tableModel.getRow(row));
                    }
                }
            }
        });

        // Visualization Callback for clicking an Object
        visualPanel.setOnClickCallback(this::editSelected);

        // UI Trigger Logic bindings
        btnAdd.addActionListener(e -> addNewItem());
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                editSelected(tableModel.getRow(row));
            }
        });
        btnRemove.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                deleteItem(tableModel.getRow(row));
            }
        });
        btnClear.addActionListener(e -> executeServerCommand("clear", ""));
        btnInfo.addActionListener(e -> executeServerCommand("info", ""));
        btnAddMin.addActionListener(e -> addNewItemIfMin());
        btnRemoveGreater.addActionListener(e -> removeGreaterItem());

        btnFilterSpeed.addActionListener(e -> {
            String speed = JOptionPane.showInputDialog(this, bundle.getString("btn_filter_speed"));
            if (speed != null) executeServerCommand("filter_by_impact_speed", speed);
        });

        btnDescending.addActionListener(e -> executeServerCommand("print_descending", ""));

        btnScript.addActionListener(e -> {
            String file = JOptionPane.showInputDialog(this, bundle.getString("btn_script"));
            if (file != null) executeServerCommand("execute_script", file);
        });

        applyLocalization();
        startPeriodicDataPoller();
    }

    private void applyLocalization() {
        setTitle(bundle.getString("title"));
        userLabel.setText(bundle.getString("user_label") + " " + username);
        tabbedPane.setTitleAt(0, bundle.getString("tab_table"));
        tabbedPane.setTitleAt(1, bundle.getString("tab_visual"));

        btnAdd.setText(bundle.getString("btn_add"));
        btnEdit.setText(bundle.getString("btn_edit"));
        btnRemove.setText(bundle.getString("btn_remove"));
        btnClear.setText(bundle.getString("btn_clear"));
        btnInfo.setText(bundle.getString("btn_info"));
        btnScript.setText(bundle.getString("btn_script"));
        btnAddMin.setText(bundle.getString("btn_add_min"));
        btnRemoveGreater.setText(bundle.getString("btn_remove_greater"));
        btnFilterSpeed.setText(bundle.getString("btn_filter_speed"));
        btnDescending.setText(bundle.getString("btn_descending"));

        tableModel.updateLocale(bundle, currentLocale);
    }

    // Dynamic Data Syncing Mechanism
    private void startPeriodicDataPoller() {
        javax.swing.Timer syncTimer = new javax.swing.Timer(1500, e -> {
            Request syncRequest = new Request("show", "", null, username, password);
            SwingWorker<Response, Void> worker = new SwingWorker<>() {
                @Override
                protected Response doInBackground() {
                    return client.sendAndReceive(syncRequest);
                }

                @Override
                protected void done() {
                    try {
                        Response res = get();
                        if (res != null && res.collection() != null) {
                            tableModel.setElements(res.collection());
                            visualPanel.setElements(res.collection());
                        }
                    } catch (Exception ignored) {}
                }
            };
            worker.execute();
        });
        syncTimer.start();
    }

    private void executeServerCommand(String name, String arg) {
        executeServerCommand(name, arg, null);
    }

    private void executeServerCommand(String name, String arg, HumanBeing payload) {
        Request req = new Request(name, arg, payload, username, password);
        new SwingWorker<Response, Void>() {
            @Override
            protected Response doInBackground() {
                return client.sendAndReceive(req);
            }

            @Override
            protected void done() {
                try {
                    Response res = get();
                    if (res != null) {
                        StringBuilder sb = new StringBuilder(res.message());

                        // IF the server returned a collection list, append it to the message box
                        if (res.collection() != null && !res.collection().isEmpty()) {
                            sb.append("\n\n");
                            for (HumanBeing hb : res.collection()) {
                                sb.append(hb.toString()).append("\n\n");
                            }
                        }

                        JOptionPane.showMessageDialog(MainWindow.this, sb.toString());
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(MainWindow.this, "Execution Error", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void addNewItem() {
        HumanFormDialog dialog = new HumanFormDialog(this, bundle, currentLocale, null);
        dialog.setVisible(true);
        if (dialog.isSucceeded()) {
            executeServerCommand("add", "", dialog.getResult());
        }
    }

    private void addNewItemIfMin() {
        HumanFormDialog dialog = new HumanFormDialog(this, bundle, currentLocale, null);        dialog.setVisible(true);
        if (dialog.isSucceeded()) {
            executeServerCommand("add_if_min", "", dialog.getResult());
        }
    }

    private void removeGreaterItem() {
        HumanFormDialog dialog = new HumanFormDialog(this, bundle, currentLocale, null);
        dialog.setVisible(true);
        if (dialog.isSucceeded()) {
            executeServerCommand("remove_greater", "", dialog.getResult());
        }
    }

    private void editSelected(HumanBeing hb) {
        if (hb == null) return;
        HumanFormDialog dialog = new HumanFormDialog(this, bundle, currentLocale, hb);
        dialog.setVisible(true);
        if (dialog.isSucceeded()) {
            executeServerCommand("update", String.valueOf(hb.id()), dialog.getResult());
        }
    }

    private void deleteItem(HumanBeing hb) {
        if (hb == null) return;
        int conf = JOptionPane.showConfirmDialog(this, bundle.getString("confirm_delete"), bundle.getString("btn_remove"), JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            executeServerCommand("remove_by_id", String.valueOf(hb.id()));
        }
    }
}
