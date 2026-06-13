package view;

import model.Airport;
import model.Flight;
import logic.SimulationEngine;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

/**
 * Renders the airport map and the flight simulation.
 * Airports are drawn as grey squares with code labels.
 * A selected airport blinks red; clicking it again deselects it.
 * During simulation, active flights are drawn as blue circles that move
 * linearly between their departure and arrival airports based on elapsed
 * simulated time. Simulation controls (Start/Pause/Reset) are embedded
 * at the bottom of this panel.
 */
public class MapPanel extends JPanel {
    private static final int AIRPORT_SIZE = 10;
    private static final int PLANE_RADIUS = 6;
    private static final int BLINK_INTERVAL_MS = 500;

    private MainWindow owner;
    private Airport selectedAirport;
    private boolean blinkState;
    private Timer blinkTimer;
    private SimulationEngine simulation;
    private JCheckBox zoomedView;
    private JButton startBtn;

    public MapPanel(MainWindow owner) {
        this.owner = owner;
        setBackground(UIManager.getColor("Panel.background"));

        blinkTimer = new Timer(BLINK_INTERVAL_MS, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                blinkState = !blinkState;
                repaint();
            }
        });

        simulation = new SimulationEngine(new Runnable() {
            public void run() { repaint(); }
        });

        addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                handleClick(e.getX(), e.getY());
            }
        });

        // Simulation control buttons (embedded at the bottom of this panel)
        setLayout(new BorderLayout());
        add(buildSimControls(), BorderLayout.SOUTH);
    }

    private JPanel buildSimControls() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setOpaque(false);

        JLabel timeLabel = new JLabel("00:00") {
            public void paint(Graphics g) {
                setText(simulation.getSimulatedTimeString());
                super.paint(g);
            }
        };
        timeLabel.setForeground(UIManager.getColor("Label.foreground"));

        startBtn = new JButton("Start");
        // Disabled until the simulation prerequisites are met (>=2 airports and >=1 flight)
        startBtn.setEnabled(false);
        startBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                simulation.start();
                owner.getTimeoutManager().pauseForSimulation();
            }
        });

        JButton pauseBtn = new JButton("Pause");
        pauseBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                simulation.pause();
                owner.getTimeoutManager().resumeFromSimulation();
            }
        });

        JButton resetBtn = new JButton("Reset");
        resetBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                simulation.reset();
                owner.getTimeoutManager().resumeFromSimulation();
            }
        });

        zoomedView = new JCheckBox("Zoomed view");
        zoomedView.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { repaint(); }
        });

        bar.add(new JLabel("Sim time: "));
        bar.add(timeLabel);
        bar.add(startBtn);
        bar.add(pauseBtn);
        bar.add(resetBtn);
        bar.add(zoomedView);
        return bar;
    }

    /** Handles a mouse click: selects the airport under the cursor, or deselects if clicked again. */
    private void handleClick(int px, int py) {
        ArrayList<Airport> airports = owner.getFlightManager().getAirports();
        AirportListPanel listPanel = owner.getAirportListPanel();

        int[] b = computeBounds();
        for (Airport a : airports) {
            if (!listPanel.isVisible(a.getCode())) continue;
            int ax = toScreenX(a.getX(), b);
            int ay = toScreenY(a.getY(), b);
            Rectangle bounds = new Rectangle(ax - AIRPORT_SIZE / 2, ay - AIRPORT_SIZE / 2, AIRPORT_SIZE, AIRPORT_SIZE);
            if (bounds.contains(px, py)) {
                if (a == selectedAirport) {
                    deselect();
                } else {
                    selectedAirport = a;
                    blinkState = true;
                    blinkTimer.start();
                    owner.getTimeoutManager().pauseForSelection();
                }
                repaint();
                return;
            }
        }
        deselect();
        repaint();
    }

    private void deselect() {
        selectedAirport = null;
        blinkTimer.stop();
        blinkState = false;
        owner.getTimeoutManager().resumeFromSelection();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        AirportListPanel listPanel = owner.getAirportListPanel();
        ArrayList<Airport> airports = owner.getFlightManager().getAirports();
        int[] b = computeBounds();

        // Draw the map area with a distinct background and border so world bounds are visible
        int padding = 30;
        int mapX = padding;
        int mapY = padding;
        int mapW = getWidth() - 2 * padding;
        int mapH = getHeight() - 40 - 2 * padding;
        g.setColor(UIManager.getColor("Panel.background"));
        g.fillRect(mapX, mapY, mapW, mapH);
        g.setColor(Color.GRAY);
        g.drawRect(mapX, mapY, mapW, mapH);

        if (simulation.isRunning() || simulation.getSimulatedMinutes() > 0) {
            drawPlanes(g, b);
        }

        for (Airport a : airports) {
            if (!listPanel.isVisible(a.getCode())) continue;
            int sx = toScreenX(a.getX(), b);
            int sy = toScreenY(a.getY(), b);

            boolean isSelected = (a == selectedAirport);
            if (isSelected && blinkState) {
                g.setColor(Color.RED);
            } else {
                g.setColor(Color.GRAY);
            }
            g.fillRect(sx - AIRPORT_SIZE / 2, sy - AIRPORT_SIZE / 2, AIRPORT_SIZE, AIRPORT_SIZE);
            g.setColor(Color.DARK_GRAY);
            g.drawString(a.getCode(), sx + AIRPORT_SIZE / 2 + 2, sy + 4);
        }
    }

    /** Draws each in-flight plane as a blue circle interpolated between its two airports. */
    private void drawPlanes(Graphics g, int[] b) {
        ArrayList<int[]> departures = simulation.computeActualDepartures(owner.getFlightManager().getFlights());
        ArrayList<Flight> flights = owner.getFlightManager().getFlights();
        int now = simulation.getSimulatedMinutes();

        for (int i = 0; i < flights.size(); i++) {
            Flight f = flights.get(i);
            int[] dep = departures.get(i);
            int departMinute = dep[0];
            int arriveMinute = dep[1];
            if (now < departMinute || now > arriveMinute) continue;

            double progress = (double)(now - departMinute) / (arriveMinute - departMinute);
            int x1 = toScreenX(f.getFrom().getX(), b);
            int y1 = toScreenY(f.getFrom().getY(), b);
            int x2 = toScreenX(f.getTo().getX(), b);
            int y2 = toScreenY(f.getTo().getY(), b);
            int px = (int)(x1 + progress * (x2 - x1));
            int py = (int)(y1 + progress * (y2 - y1));

            g.setColor(Color.BLUE);
            g.fillOval(px - PLANE_RADIUS, py - PLANE_RADIUS, PLANE_RADIUS * 2, PLANE_RADIUS * 2);
        }
    }

    /**
     * Returns coordinate bounds for the map.
     * In normal mode: fixed world bounds so positions are absolute.
     * In zoomed mode: tightest bounds around existing airports so they fill the map area.
     */
    private int[] computeBounds() {
        if (!zoomedView.isSelected()) return new int[]{-180, 180, -90, 90};

        ArrayList<Airport> airports = owner.getFlightManager().getAirports();
        if (airports.isEmpty()) return new int[]{-180, 180, -90, 90};

        int minX = airports.get(0).getX(), maxX = airports.get(0).getX();
        int minY = airports.get(0).getY(), maxY = airports.get(0).getY();
        for (Airport a : airports) {
            if (a.getX() < minX) minX = a.getX();
            if (a.getX() > maxX) maxX = a.getX();
            if (a.getY() < minY) minY = a.getY();
            if (a.getY() > maxY) maxY = a.getY();
        }
        // Guard against all airports sharing one axis (would cause division by zero)
        if (minX == maxX) { minX--; maxX++; }
        if (minY == maxY) { minY--; maxY++; }
        return new int[]{minX, maxX, minY, maxY};
    }

    /** Maps a logical X coordinate to a pixel X position within this panel. */
    private int toScreenX(int logX, int[] b) {
        int padding = 30;
        int w = getWidth() - 2 * padding;
        return padding + (int)((logX - b[0]) / (double)(b[1] - b[0]) * w);
    }

    /** Maps a logical Y coordinate to a pixel Y position, flipping the axis (Y grows downward on screen). */
    private int toScreenY(int logY, int[] b) {
        int padding = 30;
        int h = getHeight() - 40 - 2 * padding;
        return padding + (int)((b[3] - logY) / (double)(b[3] - b[2]) * h);
    }

    public void refresh() {
        deselect();
        updateStartButtonState();
        repaint();
    }

    /** Enables the Start button only when the simulation can run: at least 2 airports and 1 flight. */
    private void updateStartButtonState() {
        boolean canStart = owner.getFlightManager().getAirports().size() >= 2
                        && owner.getFlightManager().getFlights().size() >= 1;
        startBtn.setEnabled(canStart);
    }

    public SimulationEngine getSimulation() { return simulation; }
}
