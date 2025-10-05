package model;


import static utilities.InputValidator.validateCoordinates;
import static utilities.InputValidator.validateField;

public class Coordinates {
    private final double x;
    private final double y;

    private static final double MIN_COORD = -90.0;
    private static final double MAX_COORD = 90.0;


    public Coordinates(double x, double y) throws ModelException.InvalidCoordinatesException {
        validateCoordinates(x, y);
        this.x = x;
        this.y = y;
    }
    public Coordinates(String str) throws ModelException.InvalidCoordinatesException, ModelException.InvalidFormatException {
        validateCoordinates(str);
        String strippedStr = str.replace("(", "").replace(")", "");
        String[] strCoords = strippedStr.split(",");
        double x = Double.parseDouble(strCoords[0].trim());
        double y = Double.parseDouble(strCoords[1].trim());

        this.x = x;
        this.y = y;
    }
    public double getX() { return x; }
    public double getY() { return y; }


    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
