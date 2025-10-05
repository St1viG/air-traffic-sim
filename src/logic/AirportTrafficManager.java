package logic;

import model.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    //OVO POTENCIJALNO PODELITI U VALIDATOR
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

    public void addFlight(String departureAirport, String arrivalAirport, String departureTime, int flightLength) {
        //PROVERAVA DAL JE SVE OK
        //AKO NIJE THROW
        Flight newFlight = new Flight(airportMap.get(departureAirport),airportMap.get(arrivalAirport),departureTime,flightLength);
        System.out.println(newFlight);
        this.flightList.add(newFlight);
    }

    public void importData(){

    }

    public void exportData(){

    }

    public List<Airport> getAirports() {
        return airportList;
    }
    public List<Flight> getFlights() {
        return flightList;
    }
}
