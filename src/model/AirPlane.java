package model;

import java.awt.*;
import java.util.Objects;

public class AirPlane {

    private  Point currentPosition;
    private final int takeoffTime;
    private int currentFlightMin;
    private final Flight flight;

    public AirPlane(Flight flight, int takeoffTime) {
        this.flight = flight;
        this.takeoffTime = takeoffTime;
        this.currentPosition = null;
        this.currentFlightMin = 0;
    }

    public void updatePosition(int takeoffTime, Point targetPosition) {
        this.currentFlightMin = takeoffTime;
        if (targetPosition != null) {
            this.currentPosition = targetPosition;
        }
    }

    public Flight getFlight() { return flight; }
    public long getCurrentFlightMinutes() { return currentFlightMin; }
    public long getFlightDuration() { return flight.getFlightDuration(); }
    public Point getCurrentPosition() { return currentPosition; }
    public int getTakeoffMins() { return flight.getDepartureTime(); }

    public boolean hasArrived(){
        return Objects.equals(currentPosition, new Point((int) flight.getArrivalIATA().getCoord().getX(), (int) flight.getArrivalIATA().getCoord().getY()));
    }

}
