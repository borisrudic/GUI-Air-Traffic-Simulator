package view;

import model.Airport;
import model.Flight;
import logic.FlightManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;

/**
 * Tab panel for adding new flights.
 * Contains a form for entering departure/arrival airport codes, departure time,
 * and duration. Both airports must already exist in the system.
 * A read-only table shows all flights currently registered.
 */
public class FlightPanel extends JPanel {
    private MainWindow owner;
    private JTextField fromField, toField, departureField, durationField;
    private DefaultTableModel tableModel;

    public FlightPanel(MainWindow owner) {
        this.owner = owner;
        setLayout(new BorderLayout(5, 5));
        add(buildForm(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridLayout(2, 4, 5, 5));
        form.setBorder(BorderFactory.createTitledBorder("Add Flight"));

        fromField = new JTextField();
        toField = new JTextField();
        departureField = new JTextField();
        durationField = new JTextField();

        form.add(new JLabel("From (code):")); form.add(fromField);
        form.add(new JLabel("To (code):")); form.add(toField);
        form.add(new JLabel("Departure (HH:MM):")); form.add(departureField);
        form.add(new JLabel("Duration (minutes):")); form.add(durationField);

        JButton addBtn = new JButton("Add Flight");
        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { addFlight(); }
        });

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(form, BorderLayout.CENTER);
        wrapper.add(addBtn, BorderLayout.SOUTH);
        return wrapper;
    }

    private JScrollPane buildTable() {
        tableModel = new DefaultTableModel(new String[]{"From", "To", "Departure", "Duration (min)"}, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        return new JScrollPane(new JTable(tableModel));
    }

    /** Validates the form inputs and adds a new flight to the FlightManager if all checks pass. */
    private void addFlight() {
        String fromCode = fromField.getText().trim().toUpperCase();
        String toCode = toField.getText().trim().toUpperCase();
        String depText = departureField.getText().trim();
        String durText = durationField.getText().trim();

        FlightManager fm = owner.getFlightManager();
        Airport from = fm.findByCode(fromCode);
        Airport to = fm.findByCode(toCode);

        if (from == null) {
            owner.showError("Departure airport \"" + fromCode + "\" not found. Add it in the Airports tab first.");
            return;
        }
        if (to == null) {
            owner.showError("Arrival airport \"" + toCode + "\" not found. Add it in the Airports tab first.");
            return;
        }
        if (from == to) {
            owner.showError("Departure and arrival airports cannot be the same.");
            return;
        }

        String[] timeParts = depText.split(":");
        if (timeParts.length != 2) {
            owner.showError("Departure time must be in HH:MM format (e.g. 08:30).");
            return;
        }
        int hour, minute, duration;
        try {
            hour = Integer.parseInt(timeParts[0]);
            minute = Integer.parseInt(timeParts[1]);
        } catch (NumberFormatException e) {
            owner.showError("Departure time must be in HH:MM format (e.g. 08:30).");
            return;
        }
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            owner.showError("Invalid time. Hours must be 0-23 and minutes 0-59.");
            return;
        }
        try {
            duration = Integer.parseInt(durText);
        } catch (NumberFormatException e) {
            owner.showError("Duration must be a whole number of minutes (no larger than MAXINT).");
            return;
        }
        if (duration <= 0) {
            owner.showError("Duration must be a positive number of minutes.");
            return;
        }

        Flight flight = new Flight(from, to, hour, minute, duration);
        fm.addFlight(flight);
        tableModel.addRow(new Object[]{fromCode, toCode, flight.getDepartureString(), duration});
        fromField.setText(""); toField.setText(""); departureField.setText(""); durationField.setText("");
        owner.getMapPanel().refresh(); // re-evaluate the Start button's enabled state
        owner.setStatus("Flight " + fromCode + " -> " + toCode + " added.");
    }

    /** Clears and repopulates the table from the current FlightManager state. */
    public void refresh() {
        tableModel.setRowCount(0);
        for (Flight f : owner.getFlightManager().getFlights()) {
            tableModel.addRow(new Object[]{f.getFrom().getCode(), f.getTo().getCode(), f.getDepartureString(), f.getDuration()});
        }
    }
}
