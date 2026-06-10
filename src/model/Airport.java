package model;

/**
 * Represents an airport in the simulation.
 * Coordinates follow a simplified flat-map system:
 * x in [-180, 180] (longitude-like) and y in [-90, 90] (latitude-like).
 */
public class Airport {
    private String code; // unique 3-letter IATA-style identifier
    private String name;
    private int x;      // horizontal map position
    private int y;      // vertical map position

    public Airport(String code, String name, int x, int y) {
        this.code = code;
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public String toString() {
        return code + " - " + name + " (" + x + ", " + y + ")";
    }
}
