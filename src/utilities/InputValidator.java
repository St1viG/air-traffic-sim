package utilities;

import model.ModelException;

public class InputValidator {
    public static void validateCoordinates(double x, double y) throws ModelException.InvalidCoordinatesException {
        if (x < -90.0 || x > 90.0 || y < -90.0 || y > 90.0) {
            throw new ModelException.InvalidCoordinatesException(" " + x + " and " + y);
        }
    }
    public static void validateCoordinates(String str) throws ModelException.InvalidFormatException {
//        if(!str.matches()) {
//            throw new ModelException.InvalidFormatException("Coordinates required format: (x,y)");
//        }
    }
    public static void validateIATA(String IATA) throws ModelException.InvalidIATAFormatException, ModelException.InvalidFormatException {
        validateField(IATA);
        if (!IATA.matches("^[A-Z]{3}$"))
                throw new ModelException.InvalidIATAFormatException(IATA);
    }

    public static void validateField(String field) throws  ModelException.InvalidFormatException {
            if(field == null)
                throw new ModelException.InvalidFormatException("Field cannot be empty");
            if (field.trim().isEmpty()) {
                throw new ModelException.InvalidFormatException("Field cannot be empty.");
            }
    }

}
