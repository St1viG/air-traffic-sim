package controller;

import gui.*;
import gui.map.MapCanvas;
import logic.AirportTrafficManager;
import logic.AirportTrafficManagerException;
import model.Airport;
import model.Coordinates;
import model.Flight;
import model.ModelException;
import simulation.Dispatcher;
import simulation.PlaneManager;
import simulation.Simulator;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

import static csv.CSVHandler.loadAirports;
import static csv.CSVHandler.loadFlights;
import static utilities.InputValidator.validateField;


public class TrafficController {

    private final AirportTrafficManager manager;
    private final MainWindow mainWindow;
    private final Simulator simulator;
    private final Dispatcher dispatcher;
    private final PlaneManager planeManager;
    private final InactivityManager inactivityManager;

    private Timer blinkTimer;
    private static final int BLINK_RATE = 300;

    public TrafficController(AirportTrafficManager airportTrafficManager, MainWindow mainWindow) {
        this.manager = airportTrafficManager;
        this.mainWindow = mainWindow;
        this.simulator = new Simulator(this);
        this.planeManager = new PlaneManager(this.manager);
        this.dispatcher = new Dispatcher();
        this.inactivityManager = new InactivityManager(mainWindow);

        setupListeners();
        inactivityManager.reset();
    }

    private void setupListeners() {
        mainWindow.getInputDisplayPanel().getAirportInputPanel().getAddAirportButton()
                .addActionListener(_ -> handleAddAirport());
        mainWindow.getInputDisplayPanel().getFlightInputPanel().getAddFlightButton()
                .addActionListener(_ -> handleAddFlight());
        mainWindow.getAirportImportItem().addActionListener(_ -> handleImportAirports());
        mainWindow.getFlightImportItem().addActionListener(_ -> handleImportFlights());
        mainWindow.getAirportExportItem().addActionListener(_ -> handleExportAirports());
        mainWindow.getFlightExportItem().addActionListener(_ -> handleExportFlights());
        mainWindow.getInputDisplayPanel().getSimulationPanel().getStartButton().addActionListener(_ -> {
            inactivityManager.pause();
            if (!simulator.isRunning() && !simulator.isPaused()) {
                setupSimulationFlights();
            }
            simulator.startSim();
        });
        mainWindow.getInputDisplayPanel().getSimulationPanel().getPauseButton().addActionListener(_ -> {
            simulator.pauseSim();
            inactivityManager.resume();
        });
        mainWindow.getInputDisplayPanel().getSimulationPanel().getResetButton().addActionListener(_ -> {
            simulator.resetSim();
            planeManager.reset();
            dispatcher.reset();
            updateMapView();
            inactivityManager.resume();
        });
        mainWindow.getMapPanel().addMouseListener(new AirportSelectionMouseListener());
        mainWindow.getInputDisplayPanel().getAirportViewButton().addActionListener(_ -> {
            mainWindow.getInputDisplayPanel().showView("Airport");
            inactivityManager.reset();
        });
        mainWindow.getInputDisplayPanel().getFlightViewButton().addActionListener(_ -> {mainWindow.getInputDisplayPanel().showView("Flight");
        inactivityManager.reset();});
    }

    private void handleAddAirport() {
        inactivityManager.reset();
        AirportInputPanel inputPanel = mainWindow.getInputDisplayPanel().getAirportInputPanel();
        try {
            String name = inputPanel.getNameInput();
            String IATA = inputPanel.getIATAInput();
            double xCoord = Double.parseDouble(inputPanel.getXCoordInput());
            double yCoord = Double.parseDouble(inputPanel.getYCoordInput());

            Coordinates Coords = new Coordinates(xCoord, yCoord);

            validateField(name);
            validateField(IATA);
            manager.addAirport(name, IATA, Coords.getX(), Coords.getY());

        }catch(NumberFormatException e){
            new ErrorMessage(mainWindow, "Coordinates must be of type double").display();
        } catch (ModelException | AirportTrafficManagerException  e) {
            new ErrorMessage(mainWindow, e.getMessage()).display();
        }
        updateAirportDisplay();
        this.mainWindow.getInputDisplayPanel().getFlightInputPanel().updateAirportChoices();
        updateMapView();
        inputPanel.clearFields();
    }

    private void handleAddAirport(Airport airport) {
        inactivityManager.reset();
        try {
            manager.addAirport(airport);
        }catch(ModelException.InvalidCoordinatesException e){

        }
        catch (Exception e) {
            new ErrorMessage(mainWindow, e.getMessage()).display();
        }
    }

    private void handleAddFlight(Flight flight) {
        inactivityManager.reset();
        try {
            manager.addFlight(flight);
        } catch (Exception e) {
            new ErrorMessage(mainWindow, e.getMessage()).display();
        }
    }

    private void handleAddFlight() {
        inactivityManager.reset();
        FlightInputPanel inputPanel = mainWindow.getInputDisplayPanel().getFlightInputPanel();

        String departureAirport = inputPanel.getDepartureAirport();
        String arrivalAirport = inputPanel.getArrivalAirport();
        String departureTime = inputPanel.getDepartureTime();
        String flightDuration = inputPanel.getFlightDuration();

        try {
            manager.addFlight(departureAirport, arrivalAirport, departureTime, Integer.parseInt(flightDuration));
        } catch (Exception e) {
            new ErrorMessage(mainWindow, e.getMessage()).display();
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
                    flight.getDepartureIATA().getIATA(),
                    flight.getArrivalIATA().getIATA(),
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
            mainWindow.getMapPanel().setAirplanes(planeManager.getActivePlanes());
            mainWindow.getMapPanel().repaint();
        }
    }

    public void executeSimulationStep() {
        String currentTimeStr = simulator.getCurrentTime();
        String[] parts = currentTimeStr.split(":");
        int currentTime = Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);

        List<Flight> dispatchedFlights = dispatcher.checkAndDispatchFlights(currentTime);
        for (Flight flight : dispatchedFlights) {
            if(!flight.getArrivalIATA().isBlocked())
                planeManager.addActiveAirplane(flight, currentTime);
        }

        planeManager.updateAllPlanes(currentTime);

        updateMapView();
    }


    private void setupSimulationFlights() {
        dispatcher.reset();
        planeManager.reset();

        for (Flight flight : manager.getFlights()) {
            dispatcher.enqueueFlight(flight);
        }
    }

    private class AirportSelectionMouseListener extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            inactivityManager.reset();
            Point click = e.getPoint();
            MapCanvas mapPanel = mainWindow.getMapPanel();
            Airport clickedAirport = mapPanel.getAirportIATA(click.x, click.y);

            if (clickedAirport != null) {
                if (clickedAirport.equals(mapPanel.getSelectedAirport())) {
                    stopBlinking();
                } else {
                    startBlinking(clickedAirport);
                }
            }
        }
    }
    private void startBlinking(Airport airport) {
        inactivityManager.pause();
        stopBlinkingTimer();
        MapCanvas mapaPanel = mainWindow.getMapPanel();
        mapaPanel.setSelectedAirport(airport);
        this.blinkTimer = new Timer(true);
        this.blinkTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                mapaPanel.setBlinking(!mapaPanel.isBlinking());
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
        inactivityManager.resume();
    }

    private void stopBlinkingTimer() {
        if (this.blinkTimer != null) {
            this.blinkTimer.cancel();
            this.blinkTimer = null;
        }
    }

    public void updateSimTimeDisplay() {
        SimulationPanel simPanel = mainWindow.getSimulationPanel();
        simPanel.updateTime(simulator.getCurrentTime());
    }

    public void handleImportAirports() {
        inactivityManager.reset();
        FileDialog fileDialog = new FileDialog(mainWindow, "Select csv file for import", FileDialog.LOAD);
        fileDialog.setVisible(true);
        String path = fileDialog.getDirectory() + fileDialog.getFile();
        if (fileDialog.getFile() == null) return;
        try {
            List<Airport> l = loadAirports(path);
            for (Airport airport : l) {
                handleAddAirport(airport);
            }
            updateAirportDisplay();
            this.mainWindow.getInputDisplayPanel().getFlightInputPanel().updateAirportChoices();
            updateMapView();
        } catch (Exception e) {
            new ErrorMessage(mainWindow, e.getMessage()).display();
        }
    }

    public void handleImportFlights() {
        inactivityManager.reset();
        FileDialog fileDialog = new FileDialog(mainWindow, "Select csv file for import", FileDialog.LOAD);
        fileDialog.setVisible(true);
        String path = fileDialog.getDirectory() + fileDialog.getFile();
        if (fileDialog.getFile() == null) return;
        try {
            List<Flight> l = loadFlights(path, manager.getAirportMap());
            for (Flight flight : l) {
                handleAddFlight(flight);
            }
            updateFlightDisplay();
        } catch (Exception e) {
            new ErrorMessage(mainWindow, e.getMessage()).display();
        }
    }

    private void handleExportFlights() {
        inactivityManager.reset();
        FileDialog fileDialog = new FileDialog(mainWindow, "export flights", FileDialog.SAVE);
        fileDialog.setFile("flights.csv");
        fileDialog.setVisible(true);
        String path = fileDialog.getDirectory() + fileDialog.getFile();
        if (fileDialog.getFile() == null) return;
        try {
            manager.exportFlights(path);
        } catch (Exception e) {
            new ErrorMessage(mainWindow, "Unexpected error when exporting:  " + e.getMessage()).display();
        }
    }

    private void handleExportAirports() {
        inactivityManager.reset();
        FileDialog fileDialog = new FileDialog(mainWindow, "export airports", FileDialog.SAVE);
        fileDialog.setFile("airports.csv");
        fileDialog.setVisible(true);
        String path = fileDialog.getDirectory() + fileDialog.getFile();
        if (fileDialog.getFile() == null) return;
        try {
            manager.exportAirports(path);
        } catch (Exception e) {
            new ErrorMessage(mainWindow, "Unexpected error when exporting:  " + e.getMessage()).display();
        }
    }
}