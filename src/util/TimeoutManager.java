package util;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Closes the application automatically after 60 seconds of inactivity.
 * In the last 5 seconds a warning dialog is shown; the user can choose to continue.
 * The timer can be paused (e.g. while an airport is selected or simulation is running)
 * and reset on any user interaction via MainWindow's AWTEventListener.
 */
public class TimeoutManager {
    private static final int TIMEOUT_SECONDS = 60;
    private static final int WARNING_SECONDS = 5;

    private JFrame owner;
    private Timer timer;          // Swing timer — fires on the EDT every 1 second
    private int secondsRemaining;
    private boolean paused;
    private boolean warningShown; // prevents showing the dialog more than once per countdown

    public TimeoutManager(JFrame owner) {
        this.owner = owner;
        secondsRemaining = TIMEOUT_SECONDS;
        paused = false;
        warningShown = false;
        timer = new Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (paused) return;
                secondsRemaining--;
                if (secondsRemaining == WARNING_SECONDS && !warningShown) {
                    warningShown = true;
                    // Stop the timer before showing the dialog so the countdown
                    // does not continue behind the modal window.
                    timer.stop();
                    showWarning();
                } else if (secondsRemaining <= 0) {
                    timer.stop();
                    owner.dispose();
                }
            }
        });
        timer.start();
    }

    /** Shows the "continue?" dialog and either resets or closes the app. */
    private void showWarning() {
        int choice = JOptionPane.showConfirmDialog(
            owner,
            "The application will close in " + WARNING_SECONDS + " seconds due to inactivity.\nDo you want to continue?",
            "Inactivity Warning",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            reset();
            timer.start();
        } else {
            owner.dispose();
        }
    }

    /** Resets the countdown to 60 seconds (called on any user activity). */
    public void reset() {
        secondsRemaining = TIMEOUT_SECONDS;
        warningShown = false;
    }

    /** Suspends the countdown without stopping the underlying Swing Timer. */
    public void pause() { paused = true; }

    /** Resumes the countdown after a previous pause. */
    public void resume() { paused = false; }

    /** Permanently stops the timer (called when the app is closing). */
    public void stop() { timer.stop(); }
}
