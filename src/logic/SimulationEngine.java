package logic;

import model.Flight;
import java.util.ArrayList;
import javax.swing.SwingUtilities;

public class SimulationEngine {
    private static final int UPDATE_INTERVAL_MS = 200;
    // 1 real second = 10 simulated minutes; each tick is 200ms = 2 simulated minutes
    private static final int SIM_MINUTES_PER_TICK = 2;

    private Thread simulationThread;
    private volatile boolean running;
    private volatile int simulatedMinutes;
    private Runnable onTick;

    public SimulationEngine(Runnable onTick) {
        this.onTick = onTick;
        simulatedMinutes = 0;
        running = false;
    }

    public void start() {
        if (running) return;
        running = true;
        simulationThread = new Thread(new Runnable() {
            public void run() {
                while (running) {
                    try {
                        Thread.sleep(UPDATE_INTERVAL_MS);
                    } catch (InterruptedException e) {
                        break;
                    }
                    simulatedMinutes += SIM_MINUTES_PER_TICK;
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if (onTick != null) onTick.run();
                        }
                    });
                }
            }
        });
        simulationThread.setDaemon(true);
        simulationThread.start();
    }

    public void pause() {
        running = false;
        if (simulationThread != null) {
            simulationThread.interrupt();
            simulationThread = null;
        }
    }

    public void reset() {
        pause();
        simulatedMinutes = 0;
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                if (onTick != null) onTick.run();
            }
        });
    }

    public ArrayList<int[]> computeActualDepartures(ArrayList<Flight> flights) {
        // Build index list sorted by scheduled departure time (insertion sort)
        int[] sortedIndices = new int[flights.size()];
        for (int i = 0; i < flights.size(); i++) sortedIndices[i] = i;
        for (int i = 1; i < sortedIndices.length; i++) {
            int key = sortedIndices[i];
            int keyTime = flights.get(key).getDepartureInMinutes();
            int j = i - 1;
            while (j >= 0 && flights.get(sortedIndices[j]).getDepartureInMinutes() > keyTime) {
                sortedIndices[j + 1] = sortedIndices[j];
                j--;
            }
            sortedIndices[j + 1] = key;
        }

        // Apply queuing in chronological order, store by original index
        int[][] resultArray = new int[flights.size()][];
        ArrayList<String> usedAirports = new ArrayList<String>();
        ArrayList<Integer> nextSlot = new ArrayList<Integer>();

        for (int i = 0; i < sortedIndices.length; i++) {
            int origIdx = sortedIndices[i];
            Flight f = flights.get(origIdx);
            String code = f.getFrom().getCode();
            int scheduled = f.getDepartureInMinutes();
            int slotStart = (scheduled / 10) * 10;
            int slot = scheduled;

            int idx = usedAirports.indexOf(code);
            if (idx == -1) {
                usedAirports.add(code);
                nextSlot.add(slotStart + 10);
            } else {
                int available = nextSlot.get(idx);
                if (slotStart < available) {
                    slot = available;
                    slotStart = available;
                }
                nextSlot.set(idx, slotStart + 10);
            }
            resultArray[origIdx] = new int[]{slot, slot + f.getDuration()};
        }

        ArrayList<int[]> result = new ArrayList<int[]>();
        for (int i = 0; i < flights.size(); i++) result.add(resultArray[i]);
        return result;
    }

    public boolean isRunning() { return running; }
    public int getSimulatedMinutes() { return simulatedMinutes; }

    public String getSimulatedTimeString() {
        int h = (simulatedMinutes / 60) % 24;
        int m = simulatedMinutes % 60;
        return String.format("%02d:%02d", h, m);
    }
}
