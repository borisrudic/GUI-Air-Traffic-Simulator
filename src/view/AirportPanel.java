package view;

import model.Airport;
import logic.FlightManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

/**
 * Tab panel for adding new airports.
 * Contains a form for entering code, name, and coordinates,
 * and a read-only table listing all airports currently in the system.
 * Input is validated (unique 3-letter code, coordinate ranges) before adding.
 */
public class AirportPanel extends JPanel {
    private MainWindow owner;
    private JTextField codeField, nameField, xField, yField;
    private DefaultTableModel tableModel;
    private JTable table;

    public AirportPanel(MainWindow owner) {
        this.owner = owner;
        setLayout(new BorderLayout(5, 5));
        add(buildForm(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridLayout(2, 4, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Add Airport"));

        codeField = new JTextField();
        nameField = new JTextField();
        xField = new JTextField();
        yField = new JTextField();

        form.add(new JLabel("Code (3 letters):")); form.add(codeField);
        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("X (-180 to 180):")); form.add(xField);
        form.add(new JLabel("Y (-90 to 90):")); form.add(yField);

        JButton addBtn = new JButton("Add Airport");
        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { addAirport(); }
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(form, BorderLayout.CENTER);
        wrapper.add(addBtn, BorderLayout.SOUTH);
        return wrapper;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(new String[]{"Code", "Name", "X", "Y"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        return new JScrollPane(table);
    }

    /** Validates the form inputs and adds a new airport to the FlightManager if all checks pass. */
    private void addAirport() {
        String code = codeField.getText().trim().toUpperCase();
        String name = nameField.getText().trim();
        String xText = xField.getText().trim();
        String yText = yField.getText().trim();

        if (code.length() != 3 || !code.matches("[A-Z]{3}")) {
            owner.showError("Airport code must be exactly 3 uppercase letters.");
            return;
        }
        if (name.isEmpty()) {
            owner.showError("Airport name cannot be empty.");
            return;
        }
        if (owner.getFlightManager().codeExists(code)) {
            owner.showError("Airport code \"" + code + "\" already exists. Each code must be unique.");
            return;
        }

        int x, y;
        try {
            x = Integer.parseInt(xText);
            y = Integer.parseInt(yText);
        } catch (NumberFormatException e) {
            owner.showError("Coordinates must be integers. Enter a whole number for X and Y.");
            return;
        }
        if (x < -180 || x > 180) {
            owner.showError("X coordinate must be between -180 and 180.");
            return;
        }
        if (y < -90 || y > 90) {
            owner.showError("Y coordinate must be between -90 and 90.");
            return;
        }

        Airport airport = new Airport(code, name, x, y);
        owner.getFlightManager().addAirport(airport);
        tableModel.addRow(new Object[]{code, name, x, y});
        codeField.setText(""); nameField.setText(""); xField.setText(""); yField.setText("");
        owner.setStatus("Airport " + code + " added.");
        owner.getMapPanel().refresh();
        owner.getAirportListPanel().refresh();
    }

    /** Clears and repopulates the table from the current FlightManager state. */
    public void refresh() {
        tableModel.setRowCount(0);
        for (Airport a : owner.getFlightManager().getAirports()) {
            tableModel.addRow(new Object[]{a.getCode(), a.getName(), a.getX(), a.getY()});
        }
    }
}
