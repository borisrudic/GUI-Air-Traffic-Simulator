package util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Closes the application automatically after 60 seconds of inactivity.
 * In the last 5 seconds a non-modal warning dialog is shown with a live countdown.
 * The countdown is driven by the same Swing timer that was already working, and
 * System.exit(0) is called from the EDT — no background threads, no nested event
 * loop conflicts.
 */
public class TimeoutManager {
    private static final int TIMEOUT_SECONDS = 60;
    private static final int WARNING_SECONDS = 5;

    private JFrame owner;
    private Timer timer;           // Swing timer — fires on the EDT every 1 second
    private int secondsRemaining;
    // Two independent pause conditions; the countdown is suspended while either is active.
    // Separate flags (rather than one shared flag or a counter) keep the two conditions
    // independent and are idempotent, so repeated Start/Reset clicks cannot unbalance them.
    private boolean selectionHold;  // true while an airport is selected on the map
    private boolean simulationHold; // true while the flight simulation is running
    private boolean warningShown;  // prevents opening the dialog more than once per countdown
    private boolean warningActive; // true while warning dialog is open — blocks reset()
    private JLabel countdownLabel; // reference kept so the timer can update it each tick

    public TimeoutManager(JFrame owner) {
        this.owner = owner;
        secondsRemaining = TIMEOUT_SECONDS;
        selectionHold = false;
        simulationHold = false;
        warningShown = false;
        warningActive = false;
        countdownLabel = null;
        timer = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Suspended while an airport is selected or the simulation is running
                if (selectionHold || simulationHold) return;
                secondsRemaining--;
                if (secondsRemaining <= WARNING_SECONDS && !warningShown) {
                    warningShown = true;
                    showWarning(); // non-modal — returns immediately, timer keeps firing
                }
                // Keep the label in sync every tick while the dialog is visible
                if (countdownLabel != null) {
                    countdownLabel.setText("Closing in: " + secondsRemaining + " seconds");
                }
                // Exit called from the EDT so no thread/shutdown-hook conflict
                if (secondsRemaining <= 0) {
                    timer.stop();
                    System.exit(0);
                }
            }
        });
        timer.start();
    }

    /**
     * Opens a non-modal always-on-top warning dialog.
     * The countdown label is updated each second by the main Swing timer.
     * Clicking Continue disposes the dialog and resets the inactivity countdown.
     */
    private void showWarning() {
        warningActive = true;

        final JDialog dialog = new JDialog(owner, "Inactivity Warning", false); // non-modal
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setAlwaysOnTop(true);

        JLabel messageLabel = new JLabel("The application will close due to inactivity.", SwingConstants.CENTER);
        countdownLabel = new JLabel("Closing in: " + secondsRemaining + " seconds", SwingConstants.CENTER);
        countdownLabel.setFont(countdownLabel.getFont().deriveFont(Font.BOLD, 16f));
        JButton continueBtn = new JButton("Continue");

        continueBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
                countdownLabel = null;
                warningActive = false;
                reset(); // safe to call now that warningActive is false
            }
        });

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(messageLabel, BorderLayout.NORTH);
        panel.add(countdownLabel, BorderLayout.CENTER);
        panel.add(continueBtn, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(320, 130));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true); // returns immediately — non-modal
    }

    /** Resets the countdown to 60 seconds (called on any user activity). */
    public void reset() {
        // Ignore activity events fired while the warning dialog is open
        if (warningActive) return;
        secondsRemaining = TIMEOUT_SECONDS;
        warningShown = false;
    }

    /** Suspends the countdown because an airport is selected on the map. */
    public void pauseForSelection() { selectionHold = true; }

    /** Clears the selection hold; the countdown resumes only if the simulation hold is also clear. */
    public void resumeFromSelection() { selectionHold = false; }

    /** Suspends the countdown because the flight simulation is running. */
    public void pauseForSimulation() { simulationHold = true; }

    /** Clears the simulation hold; the countdown resumes only if the selection hold is also clear. */
    public void resumeFromSimulation() { simulationHold = false; }

    /** Permanently stops the timer (called when the app is closing). */
    public void stop() { timer.stop(); }
}
