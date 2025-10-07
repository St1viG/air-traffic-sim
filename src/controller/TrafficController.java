package controller;

import gui.*;
import logic.AirportTrafficManager;
import logic.AirportTrafficManagerException;
import model.Airport;
import model.Coordinates;
import model.Flight;
import model.ModelException;
import java.util.List;

import gui.FlightInputPanel;
import simulation.Simulator;

import static utilities.InputValidator.validateField;


public class TrafficController {

    private  final AirportTrafficManager manager;
    private  final MainWindow mainWindow;
    private final Simulator simulator;

    private void setupListeners() {
        mainWindow.getInputDisplayPanel().getAirportInputPanel().getAddAirportButton()
                .addActionListener(_ -> handleAddAirport());

        mainWindow.getInputDisplayPanel().getFlightInputPanel().getAddFlightButton()
                .addActionListener(_ -> handleAddFlight());
        
        // mainWindow.getImportItem().addActionListener(_ -> handleImport());
        mainWindow.getInputDisplayPanel().getSimulationPanel().getStartButton().addActionListener(_ -> {simulator.startSim();});
        mainWindow.getInputDisplayPanel().getSimulationPanel().getPauseButton().addActionListener(_ -> {simulator.pauseSim();});
        mainWindow.getInputDisplayPanel().getSimulationPanel().getResetButton().addActionListener( _ -> {simulator.resetSim();});
    }


    public TrafficController(AirportTrafficManager airportTrafficMenager, MainWindow mainWindow) {

        this.manager = airportTrafficMenager;
        this.mainWindow = mainWindow;
        this.simulator = new Simulator(this);
        mainWindow.getInputDisplayPanel().getAirportViewButton().addActionListener(_ -> mainWindow.getInputDisplayPanel().showView("Airport"));

        mainWindow.getInputDisplayPanel().getFlightViewButton().addActionListener(_ -> mainWindow.getInputDisplayPanel().showView("Flight"));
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

        this.mainWindow.getInputDisplayPanel().getFlightInputPanel().updateAirportChoices();

        updateMapView();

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

        displayPanel.clearAndRepaint(airports, this);
    }

    public void updateMapView() {
        if (mainWindow != null) {
            mainWindow.getMapPanel().repaint();
        }
    }

    public void updateSimTimeDisplay(){
        SimulationPanel simPanel = mainWindow.getSimulationPanel();

        simPanel.updateTime(simulator.getCurrentTime());
    }

}
