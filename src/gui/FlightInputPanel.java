package gui;

import java.awt.*;

public class FlightInputPanel extends Panel {

    private TextField departureAirport = new TextField(3);
    private TextField arrivalAirport = new TextField(3);
    private TextField departureTime = new TextField(20);
    private TextField flightDuration = new TextField(20);
    private Button submitButton = new Button("Add Flight");


    public FlightInputPanel() {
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

        add(panel,BorderLayout.NORTH);

    }

    public void clearFields(){
        departureAirport.setText("");
        arrivalAirport.setText("");
//        coordinates.setText("");
        departureTime.setText("");
        flightDuration.setText("");
    }

    public String getDepartureAirport() { return departureAirport.getText().trim(); }
    public String getArrivalAirport() { return arrivalAirport.getText().trim(); }
    public String getDepartureTime() { return departureTime.getText().trim(); }
    public String getFlightDuration() { return flightDuration.getText().trim(); }
    public Button getAddFlightButton() { return submitButton; }

}
