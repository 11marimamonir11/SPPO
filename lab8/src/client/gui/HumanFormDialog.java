package client.gui;

import common.model.Car;
import common.model.Coordinates;
import common.model.HumanBeing;
import common.model.Mood;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.Locale;
import java.text.ParseException;

public class HumanFormDialog extends JDialog {
    private final JTextField nameField = new JTextField(15);
    private final JTextField xField = new JTextField(5);
    private final JTextField yField = new JTextField(5);
    private final JCheckBox realHeroCheck = new JCheckBox();
    private final JComboBox<String> toothpickCombo = new JComboBox<>(new String[]{"null", "true", "false"});
    private final JTextField speedField = new JTextField(10);
    private final JTextField soundtrackField = new JTextField(15);
    private final JTextField waitingField = new JTextField(10);
    private final JComboBox<Mood> moodCombo = new JComboBox<>(Mood.values());
    private final JCheckBox hasCarCheck = new JCheckBox();
    private final JTextField carNameField = new JTextField(15);
    private final JComboBox<String> carCoolCombo = new JComboBox<>(new String[]{"null", "true", "false"});

    private final JButton okButton = new JButton();
    private final JButton cancelButton = new JButton();

    private boolean succeeded = false;
    private final HumanBeing original;

    private final java.util.Locale locale;

    public HumanFormDialog(Frame parent, ResourceBundle bundle, Locale locale, HumanBeing original) {
        super(parent, true);
        this.original = original;
        this.locale = locale;
        setTitle(bundle.getString("dialog_hb_title"));
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridLayout(12, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel(bundle.getString("col_name") + ":"));
        formPanel.add(nameField);

        formPanel.add(new JLabel(bundle.getString("col_x") + ":"));
        formPanel.add(xField);

        formPanel.add(new JLabel(bundle.getString("col_y") + ":"));
        formPanel.add(yField);

        formPanel.add(new JLabel(bundle.getString("col_hero") + ":"));
        formPanel.add(realHeroCheck);

        formPanel.add(new JLabel(bundle.getString("col_toothpick") + ":"));
        formPanel.add(toothpickCombo);

        formPanel.add(new JLabel(bundle.getString("col_speed") + ":"));
        formPanel.add(speedField);

        formPanel.add(new JLabel(bundle.getString("col_soundtrack") + ":"));
        formPanel.add(soundtrackField);

        formPanel.add(new JLabel(bundle.getString("col_waiting") + ":"));
        formPanel.add(waitingField);

        formPanel.add(new JLabel(bundle.getString("col_mood") + ":"));
        formPanel.add(moodCombo);

        formPanel.add(new JLabel("Has Car?"));
        formPanel.add(hasCarCheck);

        formPanel.add(new JLabel(bundle.getString("col_car_name") + ":"));
        formPanel.add(carNameField);

        formPanel.add(new JLabel(bundle.getString("col_car_cool") + ":"));
        formPanel.add(carCoolCombo);

        okButton.setText(bundle.getString("dialog_ok"));
        cancelButton.setText(bundle.getString("dialog_cancel"));

        JPanel buttons = new JPanel();
        buttons.add(okButton);
        buttons.add(cancelButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        // Populate fields if editing
        if (original != null) {
            nameField.setText(original.name());
            xField.setText(String.valueOf(original.coordinates().x()));
            yField.setText(String.valueOf(original.coordinates().y()));
            realHeroCheck.setSelected(original.realHero());
            toothpickCombo.setSelectedItem(original.hasToothpick() == null ? "null" : String.valueOf(original.hasToothpick()));
            speedField.setText(String.valueOf(original.impactSpeed()));
            soundtrackField.setText(original.soundtrackName());
            waitingField.setText(original.minutesOfWaiting() == null ? "" : String.valueOf(original.minutesOfWaiting()));
            moodCombo.setSelectedItem(original.mood());
            if (original.car() != null) {
                hasCarCheck.setSelected(true);
                carNameField.setText(original.car().name());
                carCoolCombo.setSelectedItem(original.car().cool() == null ? "null" : String.valueOf(original.car().cool()));
            }
        }

        okButton.addActionListener(e -> {
            if (validateInput()) {
                succeeded = true;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, bundle.getString("invalid_fields"), bundle.getString("error"), JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(parent);
    }

    private boolean validateInput() {
        try {
            if (nameField.getText().trim().isEmpty()) return false;

            java.text.NumberFormat nf = java.text.NumberFormat.getInstance(locale);

            // Parse x, y coordinates
            nf.parse(xField.getText().trim()).intValue();
            nf.parse(yField.getText().trim()).intValue();

            // Parse speed
            double speed = nf.parse(speedField.getText().trim()).doubleValue();
            if (speed <= -64) return false;

            if (soundtrackField.getText().trim().isEmpty()) return false;
            if (!waitingField.getText().isEmpty()) {
                nf.parse(waitingField.getText().trim()).intValue();
            }
            if (hasCarCheck.isSelected()) {
                if (carNameField.getText().trim().isEmpty()) return false;
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public HumanBeing getResult() {
        if (!succeeded) return null;
        try {
            java.text.NumberFormat nf = java.text.NumberFormat.getInstance(locale);

            String name = nameField.getText().trim();
            int x = nf.parse(xField.getText().trim()).intValue();
            int y = nf.parse(yField.getText().trim()).intValue();
            Coordinates coordinates = new Coordinates(x, y);
            boolean realHero = realHeroCheck.isSelected();

            String toothpickStr = (String) toothpickCombo.getSelectedItem();
            Boolean hasToothpick = toothpickStr.equals("null") ? null : Boolean.valueOf(toothpickStr);

            double speed = nf.parse(speedField.getText().trim()).doubleValue();
            String soundtrack = soundtrackField.getText().trim();

            String waitStr = waitingField.getText().trim();
            Integer minutesOfWaiting = waitStr.isEmpty() ? null : nf.parse(waitStr).intValue();

            Mood mood = (Mood) moodCombo.getSelectedItem();

            Car car = null;
            if (hasCarCheck.isSelected()) {
                String carName = carNameField.getText().trim();
                String carCoolStr = (String) carCoolCombo.getSelectedItem();
                Boolean carCool = carCoolStr.equals("null") ? null : Boolean.valueOf(carCoolStr);
                car = new Car(carName, carCool);
            }

            int id = original != null ? original.id() : 1;
            LocalDate creationDate = original != null ? original.creationDate() : LocalDate.now();
            String owner = original != null ? original.owner() : null;

            return new HumanBeing(id, name, coordinates, creationDate, realHero,
                    hasToothpick, speed, soundtrack, minutesOfWaiting,
                    mood, car, owner);
        } catch (Exception e) {
            return null;
        }
    }

}
