package gui;

import java.awt.*;
import model.Airport;

public class AirportRowPanel extends Panel {

    private final Checkbox selectionCheckbox;
    private final Label dataLabel;

    public AirportRowPanel(Airport airport) {
        setLayout(new FlowLayout(FlowLayout.LEFT, 5, 2));

        this.selectionCheckbox = new Checkbox();
        this.selectionCheckbox.setState(airport.isSelected());

        String data = String.format("%-20s %-8s %-20s",
                airport.getName(),
                airport.getIATA(),
                "(" + airport.getCoord().getX() + ", " + airport.getCoord().getY() + ")");
        this.dataLabel = new Label(data);
        this.dataLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        this.selectionCheckbox.addItemListener(e -> { airport.setSelected(selectionCheckbox.getState()); });

        add(selectionCheckbox);
        add(dataLabel);
    }

    public Checkbox getCheckbox() {
        return selectionCheckbox;
    }
}