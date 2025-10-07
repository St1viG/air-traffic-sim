package gui;

import logic.AirportTrafficManager;

import java.awt.*;

public class InputDisplayContainer extends Panel {
    private final AirportInputPanel airportInputPanel;
    private final AirportDisplayPanel airportDisplayPanel;
    private final FlightDisplayPanel flightDisplayPanel;
    private final FlightInputPanel flightInputPanel;

    private final CardLayout cardLayout = new CardLayout();
    private final Panel viewPanel;
    private final Button airportViewButton;
    private final Button flightViewButton;
    private final SimulationPanel simulationPanel;

    public InputDisplayContainer(AirportTrafficManager manager){
        setLayout(new BorderLayout());

        this.airportInputPanel = new AirportInputPanel();
        this.flightInputPanel = new FlightInputPanel(manager);

        this.flightDisplayPanel = new FlightDisplayPanel();
        this.airportDisplayPanel = new AirportDisplayPanel();

        this.viewPanel = new Panel(cardLayout);
        this.airportViewButton = new Button("Airport View");
        this.flightViewButton = new Button("Flight View");
        this.simulationPanel = new SimulationPanel();

        Panel airportCard = new Panel(new BorderLayout());


        airportCard.add(airportInputPanel, BorderLayout.NORTH);
        airportCard.add(airportDisplayPanel, BorderLayout.CENTER);


        Panel flightCard = new Panel(new BorderLayout());
//        Panel flightContent = new Panel(new GridLayout(2, 1));
        flightCard.add(flightInputPanel, BorderLayout.NORTH);
        flightCard.add(flightDisplayPanel, BorderLayout.CENTER);
//        flightCard.add(flightContent, BorderLayout.CENTER);

        viewPanel.add(airportCard, "Airport");
        viewPanel.add(flightCard, "Flight");

        Panel controlPanel = new Panel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.add(airportViewButton);
        controlPanel.add(flightViewButton);

        add(controlPanel, BorderLayout.NORTH);
        add(viewPanel, BorderLayout.CENTER);
        add(simulationPanel, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(400, 600));
    }

    public CardLayout getCardLayout() {
        return this.cardLayout;
    }

    public Panel getViewPanel() {
        return this.viewPanel;
    }

    public void showView(String name) {
        cardLayout.show(viewPanel, name);
    }

    public Button getAirportViewButton() { return this.airportViewButton; }
    public Button getFlightViewButton() { return this.flightViewButton; }

    public AirportInputPanel getAirportInputPanel() { return this.airportInputPanel; }
    public FlightInputPanel getFlightInputPanel() { return this.flightInputPanel; }
    public FlightDisplayPanel getFlightDisplayPanel() { return this.flightDisplayPanel; }
    public AirportDisplayPanel getAirportDisplayPanel() { return this.airportDisplayPanel; }
    public SimulationPanel getSimulationPanel() { return this.simulationPanel;}

}

