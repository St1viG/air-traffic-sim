package logic;

import gui.ErrorMessage;
import model.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static csv.CSVHandler.*;
import static utilities.InputValidator.validateIATA;
import static utilities.InputValidator.validateField;

public class AirportTrafficManager {
    private List<Airport> airportList;
    private List<Flight> flightList;

    private final Map<String, Airport> airportMap;

    public AirportTrafficManager() {
        this.airportList = new ArrayList<Airport>();
        this.flightList = new ArrayList<Flight>();
        this.airportMap = new HashMap<String, Airport>();
    }
    public void addAirport(String name, String IATA, double x, double y) throws ModelException.InvalidCoordinatesException, ModelException.InvalidIATAFormatException, ModelException.InvalidFormatException, AirportTrafficManagerException {
        validateField(IATA);
        validateIATA(IATA);
        Airport newAirport =  new Airport(name, IATA, new Coordinates(x,y));
        if(airportMap.containsKey(newAirport.getIATA())) {
            throw new AirportTrafficManagerException.IATACodeAlreadyExistsException(IATA);
        }
        this.airportList.add(newAirport);
        airportMap.put(IATA, newAirport);

    }
    public void addAirport(Airport airport) throws  ModelException.InvalidCoordinatesException, ModelException.InvalidIATAFormatException, ModelException.InvalidFormatException, AirportTrafficManagerException {
        if(airportMap.containsKey(airport.getIATA())) {
            throw new AirportTrafficManagerException.IATACodeAlreadyExistsException(airport.getIATA());
        }
        this.airportList.add(airport);
        airportMap.put(airport.getIATA(), airport);
    }

    public void addFlight(String departureAirport, String arrivalAirport, String departureTime, int flightLength) {
        Flight newFlight = new Flight(airportMap.get(departureAirport),airportMap.get(arrivalAirport),departureTime,flightLength);
        System.out.println(newFlight);
        this.flightList.add(newFlight);
    }

    public void addFlight(Flight flight) {
        this.flightList.add(flight);
    }

    public List<Airport> getAirports() {
        return airportList;
    }
    public List<Flight> getFlights() {
        return flightList;
    }
    public Map<String, Airport> getAirportMap() {
        return airportMap;
    }

    public void exportAirports(String fullPath) throws IOException {
            saveAirports(fullPath, this.airportList);
    }

    public void exportFlights(String fullPath) throws IOException {
            saveFlights(fullPath, this.flightList);
    }

    public Airport getClosest(Airport blockedAirport) {
        double minDistance = Integer.MAX_VALUE;
        Airport closestAirport = null;
        for(Airport airport : this.airportList) {
            if(airport.getIATA().equals(blockedAirport.getIATA()))
                continue;
            if(!airport.isBlocked() && airport.getCoord().getDistance(blockedAirport.getCoord()) < minDistance) {
                minDistance = airport.getCoord().getDistance(blockedAirport.getCoord());
                closestAirport = airport;
            }
        }
        return closestAirport;
    }
}
