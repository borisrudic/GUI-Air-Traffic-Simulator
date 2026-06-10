package logic;

import model.Airport;
import model.Flight;
import java.io.*;
import java.util.ArrayList;

/**
 * Handles saving and loading airport/flight data in CSV and JSON formats.
 * JSON parsing is done manually (no external libraries) to stay within
 * the allowed curriculum scope.
 * All methods are static — this class has no state of its own.
 */
public class FileManager {

    /** Writes all airports and flights to a CSV file at the given path. */
    public static void saveCsv(String path, ArrayList<Airport> airports, ArrayList<Flight> flights) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(path));
        try {
            writer.write("# AIRPORTS"); writer.newLine();
            writer.write("CODE,NAME,X,Y"); writer.newLine();
            for (Airport a : airports) {
                writer.write(a.getCode() + "," + a.getName() + "," + a.getX() + "," + a.getY());
                writer.newLine();
            }
            writer.newLine();
            writer.write("# FLIGHTS"); writer.newLine();
            writer.write("FROM,TO,DEPARTURE,DURATION"); writer.newLine();
            for (Flight f : flights) {
                writer.write(f.getFrom().getCode() + "," + f.getTo().getCode() + "," + f.getDepartureString() + "," + f.getDuration());
                writer.newLine();
            }
        } finally {
            writer.close();
        }
    }

    /** Reads airports and flights from a CSV file and returns a populated FlightManager. */
    public static FlightManager loadCsv(String path) throws IOException {
        FlightManager manager = new FlightManager();
        boolean foundAirports = false;
        boolean foundFlights = false;
        BufferedReader reader = new BufferedReader(new FileReader(path));
        try {
            String line;
            boolean inAirports = false;
            boolean inFlights = false;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.equals("# AIRPORTS")) { inAirports = true; inFlights = false; foundAirports = true; continue; }
                if (line.equals("# FLIGHTS")) { inFlights = true; inAirports = false; foundFlights = true; continue; }
                if (line.isEmpty() || line.startsWith("CODE") || line.startsWith("FROM")) continue;
                String[] parts = line.split(",");
                if (inAirports) {
                    if (parts.length != 4) throw new IOException("Invalid airport line: " + line);
                    try {
                        String code = parts[0].trim();
                        String name = parts[1].trim();
                        int x = Integer.parseInt(parts[2].trim());
                        int y = Integer.parseInt(parts[3].trim());
                        manager.addAirport(new Airport(code, name, x, y));
                    } catch (NumberFormatException e) {
                        throw new IOException("Invalid coordinates in line: " + line);
                    }
                } else if (inFlights) {
                    if (parts.length != 4) throw new IOException("Invalid flight line: " + line);
                    try {
                        String fromCode = parts[0].trim();
                        String toCode = parts[1].trim();
                        String[] time = parts[2].trim().split(":");
                        if (time.length != 2) throw new IOException("Invalid departure time in line: " + line);
                        int hour = Integer.parseInt(time[0]);
                        int minute = Integer.parseInt(time[1]);
                        int duration = Integer.parseInt(parts[3].trim());
                        Airport from = manager.findByCode(fromCode);
                        Airport to = manager.findByCode(toCode);
                        if (from == null) throw new IOException("Unknown airport code: " + fromCode);
                        if (to == null) throw new IOException("Unknown airport code: " + toCode);
                        manager.addFlight(new Flight(from, to, hour, minute, duration));
                    } catch (NumberFormatException e) {
                        throw new IOException("Invalid number in flight line: " + line);
                    }
                }
            }
        } finally {
            reader.close();
        }
        if (!foundAirports || !foundFlights) {
            throw new IOException("File does not contain the expected CSV sections (# AIRPORTS and # FLIGHTS). Check the file format.");
        }
        return manager;
    }

    /** Writes all airports and flights to a JSON file at the given path. */
    public static void saveJson(String path, ArrayList<Airport> airports, ArrayList<Flight> flights) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(path));
        try {
            writer.write("{"); writer.newLine();
            writer.write("\"airports\":["); writer.newLine();
            for (int i = 0; i < airports.size(); i++) {
                Airport a = airports.get(i);
                writer.write("{\"code\":\"" + a.getCode() + "\",\"name\":\"" + a.getName() + "\",\"x\":" + a.getX() + ",\"y\":" + a.getY() + "}");
                if (i < airports.size() - 1) writer.write(",");
                writer.newLine();
            }
            writer.write("],"); writer.newLine();
            writer.write("\"flights\":["); writer.newLine();
            for (int i = 0; i < flights.size(); i++) {
                Flight f = flights.get(i);
                writer.write("{\"from\":\"" + f.getFrom().getCode() + "\",\"to\":\"" + f.getTo().getCode() + "\",\"departure\":\"" + f.getDepartureString() + "\",\"duration\":" + f.getDuration() + "}");
                if (i < flights.size() - 1) writer.write(",");
                writer.newLine();
            }
            writer.write("]"); writer.newLine();
            writer.write("}");
        } finally {
            writer.close();
        }
    }

    /** Reads airports and flights from a JSON file and returns a populated FlightManager. */
    public static FlightManager loadJson(String path) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader reader = new BufferedReader(new FileReader(path));
        try {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line.trim());
        } finally {
            reader.close();
        }
        String json = sb.toString();
        FlightManager manager = new FlightManager();

        String airportsArray = extractArray(json, "airports");
        for (String obj : splitObjects(airportsArray)) {
            String code = extractString(obj, "code");
            String name = extractString(obj, "name");
            int x = extractInt(obj, "x");
            int y = extractInt(obj, "y");
            manager.addAirport(new Airport(code, name, x, y));
        }

        String flightsArray = extractArray(json, "flights");
        for (String obj : splitObjects(flightsArray)) {
            String fromCode = extractString(obj, "from");
            String toCode = extractString(obj, "to");
            String departure = extractString(obj, "departure");
            int duration = extractInt(obj, "duration");
            String[] t = departure.split(":");
            if (t.length != 2) throw new IOException("Invalid departure time: " + departure);
            int hour, minute;
            try {
                hour = Integer.parseInt(t[0]);
                minute = Integer.parseInt(t[1]);
            } catch (NumberFormatException e) {
                throw new IOException("Invalid departure time: " + departure);
            }
            Airport from = manager.findByCode(fromCode);
            Airport to = manager.findByCode(toCode);
            if (from == null) throw new IOException("Unknown airport code: " + fromCode);
            if (to == null) throw new IOException("Unknown airport code: " + toCode);
            manager.addFlight(new Flight(from, to, hour, minute, duration));
        }

        return manager;
    }

    /** Extracts the raw content of a top-level JSON array by key (e.g. "airports"). */
    private static String extractArray(String json, String key) throws IOException {
        String marker = "\"" + key + "\":[";
        int start = json.indexOf(marker);
        if (start == -1) throw new IOException("Missing section \"" + key + "\" in JSON. Check file format.");
        start += marker.length() - 1;
        int depth = 0, end = start;
        for (int i = start; i < json.length(); i++) {
            if (json.charAt(i) == '[') depth++;
            else if (json.charAt(i) == ']') { depth--; if (depth == 0) { end = i; break; } }
        }
        return json.substring(start + 1, end);
    }

    /** Splits a flat JSON array string into individual object strings by tracking brace depth. */
    private static ArrayList<String> splitObjects(String content) {
        ArrayList<String> list = new ArrayList<String>();
        int depth = 0, start = -1;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '{') { if (depth == 0) start = i; depth++; }
            else if (c == '}') { depth--; if (depth == 0 && start != -1) list.add(content.substring(start, i + 1)); }
        }
        return list;
    }

    /** Extracts a string value from a JSON object string by key. */
    private static String extractString(String obj, String key) throws IOException {
        String marker = "\"" + key + "\":\"";
        int start = obj.indexOf(marker);
        if (start == -1) throw new IOException("Missing field \"" + key + "\" in JSON object.");
        start += marker.length();
        int end = obj.indexOf("\"", start);
        return obj.substring(start, end);
    }

    /** Extracts an integer value from a JSON object string by key. */
    private static int extractInt(String obj, String key) throws IOException {
        String marker = "\"" + key + "\":";
        int start = obj.indexOf(marker);
        if (start == -1) throw new IOException("Missing field \"" + key + "\" in JSON object.");
        start += marker.length();
        int end = start;
        while (end < obj.length() && (Character.isDigit(obj.charAt(end)) || obj.charAt(end) == '-')) end++;
        try {
            return Integer.parseInt(obj.substring(start, end));
        } catch (NumberFormatException e) {
            throw new IOException("Invalid integer for field \"" + key + "\".");
        }
    }
}
