package gui;

import java.awt.*;
import java.util.List;

import controller.TrafficController;
import model.Airport;
import java.util.ArrayList;

public class AirportDisplayPanel extends Panel {

    private final List<AirportRowPanel> rowPanels;

    private final Panel rowContainer;

    private static final String HEADER =
            String.format(" ☐ %-20s %-8s %-20s%n", "NAZIV", "IATA", "KOORD");

    public AirportDisplayPanel() {
        setLayout(new BorderLayout());

        this.rowPanels = new ArrayList<>();

        this.rowContainer = new Panel(new GridLayout(0, 1));
        this.rowContainer.setBackground(Color.WHITE);

        Label headerLabel = new Label(HEADER);
        headerLabel.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));

        ScrollPane scrollPane = new ScrollPane(ScrollPane.SCROLLBARS_AS_NEEDED);
        scrollPane.add(this.rowContainer);

        add(headerLabel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void addAirportRow(Airport airport, TrafficController trafficController) {
        AirportRowPanel rowPanel = new AirportRowPanel(airport, trafficController);
        this.rowContainer.add(rowPanel);
        this.rowPanels.add(rowPanel);

        this.rowContainer.validate();
    }

    public void clearAndRepaint(List<Airport> airports, TrafficController trafficController) {
        clearDisplay();
        for(Airport a : airports) {
            addAirportRow(a, trafficController);
        }

        this.validate();
    }

    public void clearDisplay() {
        this.rowContainer.removeAll();
        this.rowPanels.clear();
        this.rowContainer.validate();
    }

}