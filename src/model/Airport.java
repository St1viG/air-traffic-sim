package model;

public class Airport {
    private final  String name;
    private final String IATA;
    private final Coordinates coord;
    private boolean isBlocked = false;
    private boolean isSelected = true;


    public Airport(String name, String IATA, Coordinates coord) {
        this.name = name;
        this.IATA = IATA;
        this.coord = coord;
    }

    public void setSelected(boolean isSelected) {
        this.isSelected = isSelected;
    }
    public void setBlocked(boolean status) {
        this.isBlocked = status;
    }

    public String getName() { return name; }
    public String getIATA() { return IATA; }
    public Coordinates getCoord() { return coord; }
    public boolean isSelected() { return isSelected; }
    public boolean isBlocked() { return isBlocked; }


}
