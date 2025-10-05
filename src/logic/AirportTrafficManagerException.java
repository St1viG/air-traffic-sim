package logic;

public class AirportTrafficManagerException extends Exception {
    public AirportTrafficManagerException(String message) {
        super(message);
    }
    public static class IATACodeAlreadyExistsException extends AirportTrafficManagerException {
        public IATACodeAlreadyExistsException(String message) {
            super("Airport with IATA code:" + message + " already exists");
        }
    }
}
