package gui;

import java.awt.*;


public class FlightDisplayPanel extends Panel {
    private final TextArea flightListArea;

    private static final String HEADER =
            String.format("%-3s %-3s %-8s %-20s%n", "Departure", "Arrival", "Departure time", "Flight duration");

    public FlightDisplayPanel() {
        setLayout(new BorderLayout());

        this.flightListArea = new TextArea();
        this.flightListArea.setEditable(false);
        this.flightListArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        Panel paddingPanel = new Panel();
        paddingPanel.setPreferredSize(new Dimension(15, 15));
        add(paddingPanel, BorderLayout.WEST);
        this.flightListArea.setText(HEADER);
        add(flightListArea, BorderLayout.CENTER);

        setBackground(Color.WHITE);
    }

    public void addFlightRow(String departureIATA, String arrivalIATA, int departureTime, int flightDuration, int flightID) {
        String row = String.format("%-3s %-3s %-3s %-8s %-20s%n", flightID, departureIATA, arrivalIATA,  departureTime/60 + ":" + departureTime%60, flightDuration + "m");
        this.flightListArea.append(row);
    }

    public void clearDisplay() {
        this.flightListArea.setText(HEADER);
    }

}