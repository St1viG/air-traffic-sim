package gui;

import logic.AirportTrafficManager;
import model.Airport;
import java.awt.*;

public class FlightInputPanel extends Panel {

    private Choice departureAirport = new Choice();
    private Choice arrivalAirport = new Choice();
    private TextField departureTime = new TextField(20);
    private TextField flightDuration = new TextField(20);
    private Button submitButton = new Button("Add Flight");
    private final AirportTrafficManager manager;

    public FlightInputPanel(AirportTrafficManager manager) {
        this.manager = manager;

        setLayout(new BorderLayout(0, 5));
        Panel panel = new Panel();
        panel.setLayout(new GridLayout(5, 2, 10, 5));

        panel.add(new Label("Departure Airport:"));
        panel.add(departureAirport);

        panel.add(new Label("Arrival Airport:"));
        panel.add(arrivalAirport);

        panel.add(new Label("Departure Time:"));
        panel.add(departureTime);

        panel.add(new Label("flight Duration:"));
        panel.add(flightDuration);

        panel.add(new Label(""));
        panel.add(submitButton);

        Panel paddingEast = new Panel();
        paddingEast.setPreferredSize(new Dimension(15, 15));
        add(paddingEast, BorderLayout.EAST);

        Panel paddingWest = new Panel();
        paddingWest.setPreferredSize(new Dimension(15, 15));
        add(paddingWest, BorderLayout.WEST);

        add(panel,BorderLayout.CENTER);

    }

    public void updateAirportChoices(){
        departureAirport.removeAll();
        arrivalAirport.removeAll();
        for(Airport airport : manager.getAirports() ){
            departureAirport.add(airport.getIATA());
            arrivalAirport.add(airport.getIATA());
        }
    }

    public void clearFields(){
        departureAirport.select(0);
        arrivalAirport.select(0);
        departureTime.setText("");
        flightDuration.setText("");
    }

    public String getDepartureAirport() { return departureAirport.getSelectedItem(); }
    public String getArrivalAirport() { return arrivalAirport.getSelectedItem(); }
    public String getDepartureTime() { return departureTime.getText().trim(); }
    public String getFlightDuration() { return flightDuration.getText().trim(); }
    public Button getAddFlightButton() { return submitButton; }

}
