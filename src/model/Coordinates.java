package model;


import static java.lang.Math.sqrt;
import static utilities.InputValidator.validateCoordinates;
import static utilities.InputValidator.validateField;

public class Coordinates {
    private  double x;
    private  double y;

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

    public double getDistance(Coordinates c2) {
        return sqrt((this.x - c2.getX())*(this.x - c2.getX()) + (this.y - c2.getY())*(this.y - c2.getY()));
    }
    public void setCoords(double x, double y){
        try{
            validateCoordinates(x, y);
            this.x = x;
            this.y = y;
        }catch(ModelException.InvalidCoordinatesException e){
        }
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
}
