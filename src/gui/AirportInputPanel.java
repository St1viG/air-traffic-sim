package gui;

import java.awt.*;

public class AirportInputPanel extends Panel {

    private TextField name = new TextField(15);
    private TextField IATA = new TextField(3);
    private TextField xCoord = new TextField(20);
    private TextField yCoord = new TextField(20);
    private Button submitButton = new Button("Create");


    public AirportInputPanel() {
        setLayout(new BorderLayout(0, 5));
        Panel panel = new Panel();
        panel.setLayout(new GridLayout(5, 2, 10, 5));

        panel.add(new Label("Name:"));
        panel.add(name);

        panel.add(new Label("IATA:"));
        panel.add(IATA);

        panel.add(new Label("X coordinate:"));
        panel.add(xCoord);

        panel.add(new Label("Y coordinate:"));
        panel.add(yCoord);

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

    public void clearFields(){
        name.setText("");
        IATA.setText("");
//        coordinates.setText("");
        xCoord.setText("");
        yCoord.setText("");
    }

    public String getNameInput() { return name.getText().trim(); }
    public String getIATAInput() { return IATA.getText().trim(); }
//    public String getCoordInput() { return coordinates.getText().trim(); }
    public String getXCoordInput() { return xCoord.getText().trim(); }
    public String getYCoordInput() { return yCoord.getText().trim(); }
    public Button getAddAirportButton() { return submitButton; }


}
