package model;

/**
 * Represents a scheduled flight between two airports.
 * Duration is stored in minutes. Departure time is split into hour and minute
 * for easy formatting and arithmetic.
 */
public class Flight {
    private Airport from;
    private Airport to;
    private int departureHour;
    private int departureMinute;
    private int duration; // flight duration in minutes

    public Flight(Airport from, Airport to, int departureHour, int departureMinute, int duration) {
        this.from = from;
        this.to = to;
        this.departureHour = departureHour;
        this.departureMinute = departureMinute;
        this.duration = duration;
    }

    public Airport getFrom() { return from; }
    public Airport getTo() { return to; }
    public int getDepartureHour() { return departureHour; }
    public int getDepartureMinute() { return departureMinute; }
    public int getDuration() { return duration; }

    /** Returns the scheduled departure as total minutes since 00:00. */
    public int getDepartureInMinutes() {
        return departureHour * 60 + departureMinute;
    }

    /** Returns the departure time formatted as HH:MM. */
    public String getDepartureString() {
        return String.format("%02d:%02d", departureHour, departureMinute);
    }

    @Override
    public String toString() {
        return from.getCode() + " -> " + to.getCode() + " " + getDepartureString();
    }
}
