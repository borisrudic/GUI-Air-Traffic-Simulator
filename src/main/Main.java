package main;

import view.MainWindow;
import javax.swing.SwingUtilities;

/**
 * Application entry point.
 * Launches the main window on the Swing Event Dispatch Thread (EDT)
 * to ensure all GUI operations are thread-safe.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new MainWindow().setVisible(true);
            }
        });
    }
}
