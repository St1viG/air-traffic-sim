package gui;

import controller.TrafficController;
import gui.map.MapCanvas;
import logic.AirportTrafficManager;
import model.Airport;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class MainWindow  extends Frame {

    private final InputDisplayContainer inputDisplayContainer;
    private final MapCanvas mapCanvas;
    private final MenuItem airportImportItem;
    private final MenuItem airportExportItem;
    private final MenuItem flightImportItem;
    private final MenuItem flightExportItem;
    public MainWindow(String title, AirportTrafficManager manager) {
        super(title);

        this.inputDisplayContainer = new InputDisplayContainer(manager);

        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        this.airportExportItem = new MenuItem("Export airports as CSV");
        this.flightExportItem = new MenuItem("Export flights as CSV");
        this.airportImportItem = new MenuItem("Import airports from CSV");
        this.flightImportItem = new MenuItem("Import flights from CSV");

        List<Airport> airportList = manager.getAirports();
        this.mapCanvas =  new MapCanvas( manager);

        fileMenu.add(airportImportItem);
        fileMenu.add(flightImportItem);
        fileMenu.add(airportExportItem);
        fileMenu.add(flightExportItem);
        menuBar.add(fileMenu);
        setMenuBar(menuBar);

        add(mapCanvas, BorderLayout.CENTER);
        add(inputDisplayContainer, BorderLayout.WEST);
        setSize(700, 700); //?

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e){
                setVisible(false);
                System.exit(0);
            }
        });

        pack();

    }

    public InputDisplayContainer getInputDisplayPanel() { return this.inputDisplayContainer; }

    public static void main(String[] args) {
        AirportTrafficManager manager = new AirportTrafficManager();
        MainWindow window = new MainWindow("Airport Simulator", manager);
        TrafficController controller = new TrafficController(manager, window);
        window.setVisible(true);
    }

    public MapCanvas getMapPanel() {
        return this.mapCanvas;
    }


    public SimulationPanel getSimulationPanel() {
        return this.getInputDisplayPanel().getSimulationPanel();
    }

    public MenuItem getAirportImportItem(){
        return this.airportImportItem;
    }

    public MenuItem getAirportExportItem(){
        return this.airportExportItem;
    }

    public MenuItem getFlightImportItem(){
        return this.flightImportItem;
    }

    public MenuItem getFlightExportItem(){
        return this.flightExportItem;
    }

}
