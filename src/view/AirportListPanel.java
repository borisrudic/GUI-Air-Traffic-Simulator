package view;

import model.Airport;
import java.util.ArrayList;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/**
 * Sidebar panel showing all airports as checkboxes.
 * Each checkbox displays the airport code, name, and coordinates.
 * Unchecking an airport hides it from the map without removing it from the data.
 * Visibility state is reset to "visible" whenever the list is refreshed (e.g. after a file load).
 */
public class AirportListPanel extends JPanel {
    private MainWindow owner;
    private JPanel listContainer;
    private ArrayList<String> codes;
    private ArrayList<Boolean> visible;
    private ArrayList<JCheckBox> checkBoxes;

    public AirportListPanel(MainWindow owner) {
        this.owner = owner;
        codes = new ArrayList<String>();
        visible = new ArrayList<Boolean>();
        checkBoxes = new ArrayList<JCheckBox>();

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Airports"));
        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        add(new JScrollPane(listContainer), BorderLayout.CENTER);
    }

    public void refresh() {
        ArrayList<Airport> airports = owner.getFlightManager().getAirports();
        listContainer.removeAll();
        codes.clear();
        visible.clear();
        checkBoxes.clear();

        for (final Airport a : airports) {
            final String code = a.getCode();
            boolean wasVisible = true;
            JCheckBox cb = new JCheckBox("<html><b>" + code + "</b><br>" + a.getName() + "<br>(" + a.getX() + ", " + a.getY() + ")</html>", wasVisible);
            cb.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    int idx = codes.indexOf(code);
                    if (idx != -1) visible.set(idx, ((JCheckBox)e.getSource()).isSelected());
                    owner.getMapPanel().repaint();
                }
            });
            codes.add(code);
            visible.add(wasVisible);
            checkBoxes.add(cb);
            listContainer.add(cb);
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    /** Returns whether the airport with the given code should be drawn on the map. */
    public boolean isVisible(String code) {
        int idx = codes.indexOf(code);
        if (idx == -1) return true;
        return visible.get(idx);
    }
}
