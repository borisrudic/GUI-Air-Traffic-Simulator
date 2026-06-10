package logic;

import model.Airport;
import model.Flight;
import java.util.ArrayList;

/**
 * Central in-memory store for airports and flights.
 * Serves as the single source of truth shared across all panels.
 * When a file is loaded, the entire FlightManager instance is replaced
 * in MainWindow rather than merging into the existing one.
 */
public class FlightManager {
    private ArrayList<Airport> airports;
    private ArrayList<Flight> flights;

    public FlightManager() {
        airports = new ArrayList<Airport>();
        flights = new ArrayList<Flight>();
    }

    public void addAirport(Airport airport) {
        airports.add(airport);
    }

    public void addFlight(Flight flight) {
        flights.add(flight);
    }

    /** Returns true if an airport with the given code already exists. */
    public boolean codeExists(String code) {
        for (Airport a : airports) {
            if (a.getCode().equals(code)) return true;
        }
        return false;
    }

    /** Returns the airport with the given code, or null if not found. */
    public Airport findByCode(String code) {
        for (Airport a : airports) {
            if (a.getCode().equals(code)) return a;
        }
        return null;
    }

    public ArrayList<Airport> getAirports() { return airports; }
    public ArrayList<Flight> getFlights() { return flights; }

    /** Removes all airports and flights (used before loading a new file). */
    public void clear() {
        airports.clear();
        flights.clear();
    }
}
