package gui;

import controller.TrafficController;
import gui.map.MapPanel;
import logic.AirportTrafficManager;
import model.Airport;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class MainWindow  extends Frame {

    private final InputDisplayContainer inputDisplayContainer;


    public MainWindow(String title, AirportTrafficManager manager) {
        super(title);

        this.inputDisplayContainer = new InputDisplayContainer();

        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        MenuItem exportItem = new MenuItem("Export as CSV");
        MenuItem importItem = new MenuItem("Import from CSV");

        List<Airport> airportList = manager.getAirports();
        MapPanel mapPanel = new MapPanel(airportList, manager);

        fileMenu.add(importItem);
        fileMenu.add(exportItem);
        menuBar.add(fileMenu);
        setMenuBar(menuBar);

        add(mapPanel, BorderLayout.CENTER);
        add(inputDisplayContainer, BorderLayout.WEST);
        setSize(700, 700); //?

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e){
                setVisible(false);
                System.exit(0);
            }
        });

    }

    public InputDisplayContainer getInputDisplayPanel() { return this.inputDisplayContainer; }

    public static void main(String[] args) {
        AirportTrafficManager manager = new AirportTrafficManager();
        MainWindow window = new MainWindow("Airport Simulator", manager);
        TrafficController controller = new TrafficController(manager, window);
        window.setVisible(true);
    }
}
