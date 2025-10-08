package controller;

import gui.*;
import gui.map.MapCanvas;
import logic.AirportTrafficManager;
import logic.AirportTrafficManagerException;
import model.Airport;
import model.Coordinates;
import model.Flight;
import model.ModelException;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import gui.FlightInputPanel;
import simulation.Simulator;

import static csv.CSVHandler.loadAirports;
import static csv.CSVHandler.loadFlights;
import static utilities.InputValidator.validateField;


public class TrafficController {

    private  final AirportTrafficManager manager;
    private  final MainWindow mainWindow;
    private final Simulator simulator;

    private Timer blinkTimer;
    private static final int BLINK_RATE = 300;

    private void setupListeners() {
        mainWindow.getInputDisplayPanel().getAirportInputPanel().getAddAirportButton()
                .addActionListener(_ -> handleAddAirport());

        mainWindow.getInputDisplayPanel().getFlightInputPanel().getAddFlightButton()
                .addActionListener(_ -> handleAddFlight());
        
        mainWindow.getAirportImportItem().addActionListener(_ -> handleImportAirports());
        mainWindow.getFlightImportItem().addActionListener(_ -> handleImportFlights());
        mainWindow.getAirportExportItem().addActionListener(_ -> handleExportAirports());
        mainWindow.getFlightExportItem().addActionListener(_ -> handleExportFlights());
        mainWindow.getInputDisplayPanel().getSimulationPanel().getStartButton().addActionListener(_ -> {simulator.startSim();});
        mainWindow.getInputDisplayPanel().getSimulationPanel().getPauseButton().addActionListener(_ -> {simulator.pauseSim();});
        mainWindow.getInputDisplayPanel().getSimulationPanel().getResetButton().addActionListener( _ -> {simulator.resetSim();});
        mainWindow.getMapPanel().addMouseListener(new AirportSelectionMouseListener());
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

    private void handleAddAirport(Airport airport) {
        try{
            manager.addAirport(airport);
        }catch(Exception e){
            new ErrorMessage(mainWindow,  e.getMessage()).display();
        }
    }
    private void handleAddFlight(Flight flight) {
        try{
            manager.addFlight(flight);
        }catch(Exception e){
            new ErrorMessage(mainWindow,  e.getMessage()).display();
        }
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

    private class AirportSelectionMouseListener extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            Point click = e.getPoint();
            MapCanvas mapPanel = mainWindow.getMapPanel();

            Airport clickedAirport = mapPanel.getAirportIATA(click.x, click.y);

            if (clickedAirport.equals(mapPanel.getSelectedAirport())) {
                stopBlinking();
            } else {
                startBlinking(clickedAirport);
            }
        }
    }

    private void startBlinking(Airport airport) {
        stopBlinkingTimer();

        MapCanvas mapaPanel = mainWindow.getMapPanel();
        mapaPanel.setSelectedAirport(airport);

        this.blinkTimer = new Timer(true);

        this.blinkTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                boolean newState = !mapaPanel.isBlinking();
                mapaPanel.setBlinking(newState);

                mapaPanel.repaint();
            }
        }, 0, BLINK_RATE);
    }

    private void stopBlinking() {
        MapCanvas mapaPanel = mainWindow.getMapPanel();

        stopBlinkingTimer();

        mapaPanel.setSelectedAirport(null);
        mapaPanel.setBlinking(false);
        mapaPanel.repaint();
    }

    private void stopBlinkingTimer() {
        if (this.blinkTimer != null) {
            this.blinkTimer.cancel();
            this.blinkTimer = null;
        }
    }


    public void updateSimTimeDisplay(){
        SimulationPanel simPanel = mainWindow.getSimulationPanel();

        simPanel.updateTime(simulator.getCurrentTime());
    }

    public void handleImportAirports(){
        FileDialog fileDialog = new FileDialog(mainWindow, "Select csv file for import", FileDialog.LOAD);
        fileDialog.setVisible(true);

        String directory = fileDialog.getDirectory();
        String filename = fileDialog.getFile();

        if (directory == null || filename == null) {
            return;
        }

        String path = directory + filename ;
        try {
            try {
                 List<Airport> l = loadAirports(path);
                 for(Airport airport : l){
                     handleAddAirport(airport);
                 }
            } catch (Exception ex){
                new ErrorMessage(mainWindow,  ex.getMessage()).display();
            }

            updateAirportDisplay();
            this.mainWindow.getInputDisplayPanel().getFlightInputPanel().updateAirportChoices();
            updateMapView();
            updateFlightDisplay();

//            new ErrorMessage(mainWindow, "Succesfully imported data").display();

        } catch( Exception e){
            new ErrorMessage(mainWindow,  e.getMessage()).display();
        }

    }

    public void handleImportFlights(){

        FileDialog fileDialog = new FileDialog(mainWindow, "Select csv file for import", FileDialog.LOAD);

        fileDialog.setVisible(true);

        String directory = fileDialog.getDirectory();
        String filename = fileDialog.getFile();

        if (directory == null || filename == null) {
            return;
        }

        String path = directory + filename ;
        try {
            try{
            List<Flight> l  = loadFlights(path, manager.getAirportMap());
            for(Flight flight : l){
                handleAddFlight(flight);
            }
        }catch(Exception ey){
            new ErrorMessage(mainWindow, ey.getMessage()).display();
        }

        updateMapView();
        updateFlightDisplay();


    } catch( Exception e){
        new ErrorMessage(mainWindow,  e.getMessage()).display();
    }
    }


    private void handleExportFlights() {

        FileDialog fileDialog = new FileDialog(mainWindow, "export flights", FileDialog.SAVE);
        fileDialog.setFile("flights.csv");
        fileDialog.setVisible(true);

        String directory = fileDialog.getDirectory();
        String filename = fileDialog.getFile();

        String path = directory + filename ;

        try {
            manager.exportFlights(path);
//            new ErrorMessage(mainWindow, "Sucesfull export!").display();

        }catch(Exception e){
            new ErrorMessage(mainWindow, "Unexpected error when exporting:  " + e.getMessage()).display();
        }

    }

    private void handleExportAirports() {


        FileDialog fileDialog = new FileDialog(mainWindow, "export airports", FileDialog.SAVE);
        fileDialog.setFile("airports.csv");
        fileDialog.setVisible(true);

        String directory = fileDialog.getDirectory();
        String filename = fileDialog.getFile();

        String path = directory + filename ;

        try {
            manager.exportAirports(path);
//            new ErrorMessage(mainWindow, "Sucesfull export!").display();

        }catch(Exception e){
            new ErrorMessage(mainWindow, "Unexpected error when exporting:  " + e.getMessage()).display();
        }

    }
}
