package gui;

import controller.TrafficController;
import logic.AirportTrafficManager;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainWindow  extends Frame {

    // Existing fields
    private final AirportInputPanel airportInputPanel;
    private final Menu fileMenu;
    private final MenuBar menuBar;
    private final AirportDisplayPanel airportDisplayPanel;
    private final FlightDisplayPanel flightDisplayPanel;
    private final FlightInputPanel flightInputPanel;
    private final MenuItem exportItem;
    private final MenuItem importItem;

    // NEW FIELDS for CardLayout
    private final CardLayout cardLayout = new CardLayout();
    private final Panel viewPanel; // The panel that holds the two cards
    private final Button airportViewButton;
    private final Button flightViewButton;


    public MainWindow(String title) {
        super(title);

        this.airportInputPanel = new AirportInputPanel();
        this.menuBar = new MenuBar();
        this.fileMenu = new Menu("File");
        this.exportItem = new MenuItem("Export as CSV");
        this.importItem = new MenuItem("Import from CSV");
        this.airportDisplayPanel = new AirportDisplayPanel();
        this.flightInputPanel = new FlightInputPanel();
        this.flightDisplayPanel = new FlightDisplayPanel();

        // NEW CARD LAYOUT SETUP
        this.viewPanel = new Panel(cardLayout);
        this.airportViewButton = new Button("Airport View");
        this.flightViewButton = new Button("Flight View");

        // ------------------ 1. Setup Menu Bar ------------------
        fileMenu.add(importItem);
        fileMenu.add(exportItem);
        menuBar.add(fileMenu);
        setMenuBar(menuBar);

        // ------------------ 2. Create Airport Card ------------------
        Panel airportCard = new Panel(new BorderLayout());
        airportCard.add(airportInputPanel, BorderLayout.NORTH);
        // Note: For cleaner look, we can place display in the center.
        // We'll put input and display vertically.
        Panel airportContent = new Panel(new GridLayout(2, 1));
        airportContent.add(airportInputPanel);
        airportContent.add(airportDisplayPanel);
        airportCard.add(airportContent, BorderLayout.CENTER);


        // ------------------ 3. Create Flight Card ------------------
        Panel flightCard = new Panel(new BorderLayout());
        Panel flightContent = new Panel(new GridLayout(2, 1));
        flightContent.add(flightInputPanel);
        flightContent.add(flightDisplayPanel);
        flightCard.add(flightContent, BorderLayout.CENTER);

        viewPanel.add(airportCard, "Airport");
        viewPanel.add(flightCard, "Flight");

        Panel controlPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.add(airportViewButton);
        controlPanel.add(flightViewButton);

        // ------------------ 6. Assemble Main Window ------------------
        // Place control buttons at the top
        add(controlPanel, BorderLayout.NORTH);
        // Place the card-switching view panel in the center
        add(viewPanel, BorderLayout.CENTER);


        setSize(700, 700);


        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e){
                setVisible(false);
                System.exit(0);
            }
        });

        // Start by showing the Airport view
        showView("Airport");
    }

    // NEW METHOD: Expose the CardLayout to the controller
    public CardLayout getCardLayout() {
        return this.cardLayout;
    }

    // NEW METHOD: Expose the Panel that uses CardLayout to the controller
    public Panel getViewPanel() {
        return this.viewPanel;
    }

    // Helper method to switch views
    public void showView(String name) {
        cardLayout.show(viewPanel, name);
    }

    // NEW METHOD: Expose the view buttons
    public Button getAirportViewButton() { return this.airportViewButton; }
    public Button getFlightViewButton() { return this.flightViewButton; }


    // Existing Getters
    public AirportInputPanel getAirportInputPanel() { return this.airportInputPanel; }
    public FlightInputPanel getFlightInputPanel() { return this.flightInputPanel; }
    public FlightDisplayPanel getFlightDisplayPanel() { return this.flightDisplayPanel; }
    public AirportDisplayPanel getAirportDisplayPanel() { return this.airportDisplayPanel; }


    public static void main(String[] args) {
        AirportTrafficManager manager = new AirportTrafficManager();
        MainWindow window = new MainWindow("OOP2 Avio Saobraćaj - Faza A");
        TrafficController controller = new TrafficController(manager, window);
        window.setVisible(true);
    }
}