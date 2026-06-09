package model;

public class Airport {
    private String code;
    private String name;
    private int x;
    private int y;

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
