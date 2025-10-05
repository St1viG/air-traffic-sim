package model;


public class ModelException extends Exception {

    public static class InvalidCoordinatesException extends ModelException {
        public InvalidCoordinatesException(String message) {
            super("Coordinates exception: Coordinates must be between [-90,90], got:" + message);
        }
    }

    public static class InvalidIATAFormatException extends ModelException {
        public InvalidIATAFormatException(String message) {
            super("Format exception: IATA code must consist of 3 uppercase letters, got:" + message);
        }
    }

    public static class InvalidFormatException extends ModelException {
        public InvalidFormatException(String message) {
            super("Format Exception: " + message);
        }
    }

    // Konstruktori za prosleđivanje poruke nadklasi Exception
    public ModelException(String message) {
        super(message);
    }

    public ModelException(String message, Throwable cause) {
        super(message, cause);
    }
}