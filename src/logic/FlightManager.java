package logic;

import model.Airport;
import model.Flight;
import java.util.ArrayList;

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

    public boolean codeExists(String code) {
        for (Airport a : airports) {
            if (a.getCode().equals(code)) return true;
        }
        return false;
    }

    public Airport findByCode(String code) {
        for (Airport a : airports) {
            if (a.getCode().equals(code)) return a;
        }
        return null;
    }

    public ArrayList<Airport> getAirports() { return airports; }
    public ArrayList<Flight> getFlights() { return flights; }

    public void clear() {
        airports.clear();
        flights.clear();
    }
}
