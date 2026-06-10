package util;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TimeoutManager {
    private static final int TIMEOUT_SECONDS = 60;
    private static final int WARNING_SECONDS = 5;

    private JFrame owner;
    private Timer timer;
    private int secondsRemaining;
    private boolean paused;
    private boolean warningShown;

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

    public void reset() {
        secondsRemaining = TIMEOUT_SECONDS;
        warningShown = false;
    }

    public void pause() { paused = true; }
    public void resume() { paused = false; }
    public void stop() { timer.stop(); }
}
