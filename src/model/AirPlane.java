package model;

import static java.lang.Math.sqrt;

public class AirPlane {

    private  Coordinates currentCoordinates;
    private final int takeoffTime;
    private int elapsedFlightTime;
    private final Flight flight;
    private  Airport arrivalAirport;
    private int segmentDuration;

    private double vX;
    private double vY;
    private final double speed;

    public AirPlane(Flight flight, int takeoffTime) {
        this.flight = flight;
        this.takeoffTime = takeoffTime;
        this.elapsedFlightTime = 0;
        Airport departureAirport = flight.getDepartureIATA();
        this.arrivalAirport = flight.getArrivalIATA();
        try{
            this.currentCoordinates = new Coordinates(departureAirport.getCoord().getX(), departureAirport.getCoord().getY());

        long duration = flight.getFlightDuration();

        double deltaX = this.arrivalAirport.getCoord().getX() - this.currentCoordinates.getX();
        double deltaY = this.arrivalAirport.getCoord().getY() - this.currentCoordinates.getY();

        if (duration > 0) {
            this.vX = deltaX / duration;
            this.vY = deltaY / duration;
        } else {
            this.vX = 0;
            this.vY = 0;
        }}catch (ModelException.InvalidCoordinatesException e){
            System.err.println(e.getMessage());
        }
        this.speed = sqrt(vX*vX + vY*vY);
        this.segmentDuration = flight.getFlightDuration();
    }

    public void update(int deltaTime) {
        double newX = this.currentCoordinates.getX() + vX * deltaTime;
        double newY = this.currentCoordinates.getY() + vY * deltaTime;
        this.currentCoordinates.setCoords(newX, newY);

        this.elapsedFlightTime += deltaTime;
    }

    public boolean hasArrived() {
        return elapsedFlightTime >= segmentDuration;
    }

    public Flight getFlight() { return flight; }
    public Coordinates getCurrentCoordinates() { return currentCoordinates; }
    public int getTakeoffTime() { return takeoffTime; }
    public Airport getArrivalAirport() { return arrivalAirport; }

    public void redirectFlight(Airport arrivalAirport) {

        double newDeltaX = arrivalAirport.getCoord().getX() - this.currentCoordinates.getX();
        double newDeltaY = arrivalAirport.getCoord().getY() - this.currentCoordinates.getY();
        double delta = sqrt(newDeltaX*newDeltaX + newDeltaY*newDeltaY);
        double newVX = newDeltaX / delta * this.speed;
        double newVY = newDeltaY / delta * this.speed;
        int newElapsedFlightTime = (int) (delta / this.speed);
        this.arrivalAirport = arrivalAirport;
        this.vX = newVX;
        this.vY = newVY;
        this.elapsedFlightTime = 0;
        this.segmentDuration = newElapsedFlightTime;
    }

}