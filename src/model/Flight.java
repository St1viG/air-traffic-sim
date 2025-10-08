package model;

import java.lang.reflect.Array;

public class Flight {
    static int nextFlightId  = 0;
    private int flightId;
    private Airport from;
    private Airport to;
    private int departureTime;
    private int flightLength;

    public Flight(Airport from, Airport to, String departureTime, int flightLength) {
        this.flightId = nextFlightId++;
        this.from = from;
        this.to = to;
        String[] parsed =  departureTime.split(":");
        this.departureTime = Integer.parseInt(parsed[0]) * 60 +  Integer.parseInt(parsed[1]);
        this.flightLength = flightLength;
    }


    @Override
    public String toString() {
        return from.getIATA() + " " + to.getIATA() + " " + departureTime/60 + ":" + departureTime % 60 + " " + flightLength;
    }




//    public String getDepartureIATA() { return from.getIATA(); }
    public Airport getDepartureIATA() { return from; }
    public Airport getArrivalIATA() { return to; }
    public int getDepartureTime() { return departureTime; }
    public int getFlightDuration() { return flightLength; }
    public int getFlightId() { return flightId; }
}
