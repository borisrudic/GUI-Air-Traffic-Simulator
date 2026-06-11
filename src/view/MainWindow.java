package view;

import logic.FileManager;
import logic.FlightManager;
import util.TimeoutManager;
import javax.swing.*;
import javax.swing.event.MenuEvent;
import javax.swing.event.MenuListener;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

/**
 * The application's main window.
 * Hosts a tabbed layout (Airports, Flights, Map & Simulation) and the File menu
 * for saving/loading data. Also owns the TimeoutManager and wires up the
 * global activity listener that resets the inactivity countdown on any
 * key or mouse event anywhere in the application.
 */
public class MainWindow extends JFrame {
    private FlightManager flightManager;
    private TimeoutManager timeoutManager;
    private AirportPanel airportPanel;
    private FlightPanel flightPanel;
    private MapPanel mapPanel;
    private AirportListPanel airportListPanel;
    private JLabel statusBar;
    private JMenuItem saveCsv;
    private JMenuItem saveJson;

    public MainWindow() {
        flightManager = new FlightManager();
        initComponents();
        timeoutManager = new TimeoutManager(this);
    }

    private void initComponents() {
        setTitle("Aviation Traffic Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setJMenuBar(buildMenuBar());

        airportPanel = new AirportPanel(this);
        flightPanel = new FlightPanel(this);
        mapPanel = new MapPanel(this);
        airportListPanel = new AirportListPanel(this);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Airports", airportPanel);
        tabs.addTab("Flights", flightPanel);

        JSplitPane mapSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, airportListPanel, mapPanel);
        mapSplit.setDividerLocation(250);
        tabs.addTab("Map & Simulation", mapSplit);

        statusBar = new JLabel(" Ready");
        statusBar.setBorder(BorderFactory.createEtchedBorder());

        add(tabs, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        // Reset inactivity timer on any key or mouse event
        AWTEventListener activityListener = new AWTEventListener() {
            public void eventDispatched(AWTEvent event) {
                if (timeoutManager != null) timeoutManager.reset();
            }
        };
        Toolkit.getDefaultToolkit().addAWTEventListener(activityListener,
            AWTEvent.KEY_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");

        saveCsv = new JMenuItem("Save as CSV...");
        saveCsv.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { saveFile("csv"); }
        });

        saveJson = new JMenuItem("Save as JSON...");
        saveJson.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { saveFile("json"); }
        });

        JMenuItem loadCsv = new JMenuItem("Load CSV...");
        loadCsv.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadFile("csv"); }
        });

        JMenuItem loadJson = new JMenuItem("Load JSON...");
        loadJson.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { loadFile("json"); }
        });

        file.add(saveCsv);
        file.add(saveJson);
        file.addSeparator();
        file.add(loadCsv);
        file.add(loadJson);
        bar.add(file);

        // Enable saving only when there is something to save; re-checked each time the menu opens.
        file.addMenuListener(new MenuListener() {
            public void menuSelected(MenuEvent e) { updateSaveState(); }
            public void menuDeselected(MenuEvent e) { }
            public void menuCanceled(MenuEvent e) { }
        });
        updateSaveState();
        return bar;
    }

    /** Enables the Save items only if at least one airport or flight exists, otherwise disables them. */
    private void updateSaveState() {
        boolean hasData = !flightManager.getAirports().isEmpty()
                       || !flightManager.getFlights().isEmpty();
        saveCsv.setEnabled(hasData);
        saveJson.setEnabled(hasData);
    }

    /** Opens a save dialog and writes data in the requested format ("csv" or "json"). */
    private void saveFile(String format) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String path = chooser.getSelectedFile().getAbsolutePath();
        // Append the matching extension if the user did not type one, so the file is saved with the correct type.
        String expectedExt = "." + format;
        if (!path.toLowerCase().endsWith(expectedExt)) {
            path += expectedExt;
        }
        try {
            if (format.equals("csv")) {
                FileManager.saveCsv(path, flightManager.getAirports(), flightManager.getFlights());
            } else {
                FileManager.saveJson(path, flightManager.getAirports(), flightManager.getFlights());
            }
            setStatus("Saved to " + path);
        } catch (Exception ex) {
            showError("Could not save file: " + ex.getMessage());
        }
    }

    /**
     * Opens a load dialog, validates the file extension, parses the file,
     * and replaces the current FlightManager with the loaded data.
     */
    private void loadFile(String format) {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        String fileName = chooser.getSelectedFile().getName();
        String path = chooser.getSelectedFile().getAbsolutePath();

        if (format.equals("csv") && !fileName.toLowerCase().endsWith(".csv")) {
            showError("Wrong file type: expected a .csv file but \"" + fileName + "\" was selected.\nPlease use File > Load CSV only with .csv files.");
            return;
        }
        if (format.equals("json") && !fileName.toLowerCase().endsWith(".json")) {
            showError("Wrong file type: expected a .json file but \"" + fileName + "\" was selected.\nPlease use File > Load JSON only with .json files.");
            return;
        }

        try {
            FlightManager loaded;
            if (format.equals("csv")) {
                loaded = FileManager.loadCsv(path);
            } else {
                loaded = FileManager.loadJson(path);
            }
            flightManager = loaded;
            refreshAll();
            setStatus("Loaded from " + path);
        } catch (Exception ex) {
            showError("File has the correct extension but could not be parsed: " + ex.getMessage());
        }
    }

    /** Tells every panel to re-read data from FlightManager and redraw itself. */
    public void refreshAll() {
        airportPanel.refresh();
        flightPanel.refresh();
        mapPanel.refresh();
        airportListPanel.refresh();
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public void setStatus(String message) {
        statusBar.setText(" " + message);
    }

    public FlightManager getFlightManager() { return flightManager; }
    public TimeoutManager getTimeoutManager() { return timeoutManager; }
    public MapPanel getMapPanel() { return mapPanel; }
    public AirportListPanel getAirportListPanel() { return airportListPanel; }
}
