package controller;

import gui.*;
import gui.map.MapPanel;
import logic.AirportTrafficManager;
import logic.AirportTrafficManagerException;
import model.Airport;
import model.Coordinates;
import model.Flight;
import model.ModelException;
import java.util.List;

import static utilities.InputValidator.validateField;


public class TrafficController {

    private  final AirportTrafficManager manager;
    private  final MainWindow mainWindow;

    private void setupListeners() {
        mainWindow.getInputDisplayPanel().getAirportInputPanel().getAddAirportButton()
                .addActionListener(e -> handleAddAirport());

        mainWindow.getInputDisplayPanel().getFlightInputPanel().getAddFlightButton()
                .addActionListener(e -> handleAddFlight());

        // --- 3. Povezivanje Menija (primer za Import, bice implementirano kasnije) ---
        // mainWindow.getImportItem().addActionListener(e -> handleImport());
    }


    public TrafficController(AirportTrafficManager airportTrafficMenager, MainWindow mainWindow) {

        this.manager = airportTrafficMenager;
        this.mainWindow = mainWindow;

        mainWindow.getInputDisplayPanel().getAirportViewButton().addActionListener(e -> {
            mainWindow.getInputDisplayPanel().showView("Airport");
        });

        mainWindow.getInputDisplayPanel().getFlightViewButton().addActionListener(e -> {
            mainWindow.getInputDisplayPanel().showView("Flight");
        });
        setupListeners();
    }

    private void handleAddAirport() {
        AirportInputPanel inputPanel = mainWindow.getInputDisplayPanel().getAirportInputPanel();
    try {
        String name = inputPanel.getNameInput();
        String IATA = inputPanel.getIATAInput();
        double xCoord = Double.parseDouble(inputPanel.getXCoordInput());
        double yCoord = Double.parseDouble(inputPanel.getYCoordInput());

        Coordinates Coords = new Coordinates(xCoord, yCoord);

        System.out.println(name);
        System.out.println(IATA);
        System.out.println(Coords);

        validateField(name);
        validateField(IATA);
        manager.addAirport(name, IATA, Coords.getX(), Coords.getY());

    }catch (ModelException | AirportTrafficManagerException | NumberFormatException e){
        new ErrorMessage(mainWindow,  e.getMessage()).display();
    }
        updateAirportDisplay();

        inputPanel.clearFields();


    }

    private void handleAddFlight() {
        FlightInputPanel inputPanel = mainWindow.getInputDisplayPanel().getFlightInputPanel();

        String departureAirport = inputPanel.getDepartureAirport();
        String arrivalAirport = inputPanel.getArrivalAirport();
        String departureTime = inputPanel.getDepartureTime();
        String flightDuration = inputPanel.getFlightDuration();

        try {
            manager.addFlight(departureAirport, arrivalAirport, departureTime, Integer.parseInt(flightDuration));
        }catch(Exception e){
            new ErrorMessage(mainWindow,  e.getMessage()).display();
        }

             updateFlightDisplay();

            inputPanel.clearFields();
            
    }


    private void updateFlightDisplay() {
        FlightDisplayPanel displayPanel = mainWindow.getInputDisplayPanel().getFlightDisplayPanel();
        List<Flight> flights = manager.getFlights();

        displayPanel.clearDisplay();

        for (Flight flight : flights) {
            displayPanel.addFlightRow(
                    flight.getDepartureIATA(),
                    flight.getArrivalIATA(),
                    flight.getDepartureTime(),
                    flight.getFlightDuration(),
                    flight.getFlightId()
            );
        }
    }


    private void updateAirportDisplay() {
        AirportDisplayPanel displayPanel = mainWindow.getInputDisplayPanel().getAirportDisplayPanel();
        List<Airport> airports = manager.getAirports();

        displayPanel.clearAndRepaint(airports);
    }

    public AirportTrafficManager getManager(){
        return this.manager;
    }
}
