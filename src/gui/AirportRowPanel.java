package gui;

import java.awt.*;

import controller.TrafficController;
import model.Airport;

public class AirportRowPanel extends Panel {

    private final Checkbox selectionCheckbox;
    private final Checkbox blockedCheckbox;
    private final Label dataLabel;

    public AirportRowPanel(Airport airport, TrafficController trafficController) {
        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 2));

        this.selectionCheckbox = new Checkbox();
        this.selectionCheckbox.setState(airport.isSelected());

        this.blockedCheckbox = new Checkbox();
        this.blockedCheckbox.setState(false);

        String data = String.format("%-20s %-8s %-20s",
                airport.getName(),
                airport.getIATA(),
                "(" + airport.getCoord().getX() + ", " + airport.getCoord().getY() + ")");
        this.dataLabel = new Label(data);
        this.dataLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        this.selectionCheckbox.addItemListener(_ -> { airport.setSelected(selectionCheckbox.getState()); trafficController.updateMapView(); });
        this.blockedCheckbox.addItemListener(_ -> { airport.setBlocked(blockedCheckbox.getState()); trafficController.updateMapView(); });

        add(selectionCheckbox);
//        add(blockedCheckbox);
        add(dataLabel);
    }

    public Checkbox getCheckbox() {
        return selectionCheckbox;
    }
    public Checkbox getBlockedCheckbox() { return blockedCheckbox; }
}