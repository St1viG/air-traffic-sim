package model;

public class AirPlane {
    private final Airport departureAirport;
    private final Airport arrivalAirport;
    private final Coordinates airplaneCoords;
//    private final double directionK;
//    private final double directionN;

    public AirPlane(Airport departure, Airport arrival) {
        this.departureAirport = departure;
        this.arrivalAirport = arrival;
        this.airplaneCoords = departure.getCoord();
    }

}
