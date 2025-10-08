package csv;

public class CSVException extends Exception {


    public CSVException(String message) {
        super(message);
    }

    public static class CSVImportException extends CSVException{
        public CSVImportException(String message) {
            super(message);
        }
    }
}
