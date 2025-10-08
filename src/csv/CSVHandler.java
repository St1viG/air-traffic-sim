package csv;

import gui.ErrorMessage;
import model.Airport;
import model.Coordinates;
import model.Flight;
import model.ModelException;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CSVHandler {
    private static final String AIRPORT_HEADER = "NAME,IATA,X,Y";
    private static final String FLIGHT_HEADER = "Departure,Arrival,DepTime,Flight length";


    public static List<Airport> loadAirports(String path) throws IOException, CSVException.CSVImportException {
        List<Airport> airports = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine();
            if (line == null || !line.trim().toUpperCase().equals(AIRPORT_HEADER)) {
                throw new CSVException.CSVImportException("Invalid csv format => expected columns: " + AIRPORT_HEADER);
            }

            int counter = 0;
            int errorCounter = 0;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length != 4) {
                    errorCounter++;
                    continue;
                }
                try {
                    String name = parts[0].trim();
                    String IATA = parts[1].trim();
                    double x = Double.parseDouble(parts[2].trim());
                    double y = Double.parseDouble(parts[3].trim());

                    Coordinates coord = new Coordinates(x, y);
                    Airport A = new Airport(name, IATA, coord);
                    airports.add(A);
                    counter++;
                } catch (Exception e) {
                    errorCounter++;
                }
            }
            try{
                if(errorCounter > 0 ){
                    throw new CSVException.CSVImportException("Invalid csv format / exception in " + errorCounter + " rows");
                }
            }catch(Exception e){
//                new ErrorMessage(mainWindow,  e.getMessage()).display();
            }

        }
        return airports;
    }

    public static List<Flight> loadFlights(String path, Map<String, Airport> airportMap) throws IOException, CSVException.CSVImportException {

        List<Flight> flights = new ArrayList<>();
        int counter = 0;
        int errorCounter = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line = reader.readLine();
            if (line == null || !line.trim().equals(FLIGHT_HEADER)) {
                throw new CSVException.CSVImportException("Invalid csv format => expected columns: " + FLIGHT_HEADER);
            }


            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;


                String[] parts = line.split(",");

                if (parts.length != 4) {
                    errorCounter++;
                    continue;
                }

                try{
                    String departureIATA = parts[0].trim();
                    String arrivalIATA = parts[1].trim();

                    if(!airportMap.containsKey(departureIATA) || !airportMap.containsKey(arrivalIATA)){
                        errorCounter++;
                        continue;
                    }

                    String departureTimeStr = parts[2].trim();
                    int flightDuration = Integer.parseInt(parts[3].trim());
                    Flight F = new Flight(airportMap.get(departureIATA), airportMap.get(arrivalIATA), departureTimeStr,flightDuration );
                    flights.add(F);
                    counter++;
                }catch (Exception e){
                    errorCounter++;
                }

            }
        }catch(Exception e){
            System.out.println("INVALID FLIGHT HEADER FORMAT");
            errorCounter++;
        }
//        try{
////            if(errorCounter > 0 ){
////
////                throw new CSVException.CSVImportException("Invalid csv format / exception in " + errorCounter + " rows");
////            }
////        if(counter > 0){
////            throw new CSVException.CSVImportException("Succesfully imported " + counter + " flights");
////        }
//        }catch(Exception e){
////            new ErrorMessage(mainWindow,  e.getMessage()).display();
//        }
        return flights;
    }

    public static void saveData(String path, List<Airport> airports, List<Flight> flights) throws IOException {

            try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {

                writer.println(AIRPORT_HEADER);
                for (Airport a : airports) {
                    String line = String.format("%s,%s,%f,%f",
                            a.getName(),
                            a.getIATA(),
                            a.getCoord().getX(),
                            a.getCoord().getY()
                    );
                    writer.println(line);
                }
                writer.println();
                writer.println(FLIGHT_HEADER);
                for (Flight f : flights) {
                    String depTimeStr = f.getDepartureTime() / 60 + ":" + f.getDepartureTime() % 60;

                    String line = String.format("%s,%s,%s,%d",
                            f.getDepartureIATA(),
                            f.getArrivalIATA(),
                            depTimeStr,
                            f.getFlightDuration()
                    );
                    writer.println(line);
                }
                writer.flush();
            }

        }

        public static void saveFlights(String path, List<Flight> flights) throws IOException {
            try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {

                writer.println(FLIGHT_HEADER);

                for (Flight f : flights) {
                    int totalMinutes = f.getDepartureTime();
                    String depTimeStr = String.format("%02d:%02d", totalMinutes / 60, totalMinutes % 60);

                    String line = String.format("%s,%s,%s,%d",
                            f.getDepartureIATA(),
                            f.getArrivalIATA(),
                            depTimeStr,
                            f.getFlightDuration()
                    );
                    writer.println(line);
                }

                writer.flush();
            }
        }

        public static void saveAirports(String path, List<Airport> airports) throws IOException {
            try (PrintWriter writer = new PrintWriter(new FileWriter(path))) {

                writer.println(AIRPORT_HEADER);

                // 2. Zapisivanje Podataka
                for (Airport a : airports) {
                    // Ime, IATA, X, Y
                    String line = String.format("%s,%s,%f,%f",
                            a.getName(),
                            a.getIATA(),
                            a.getCoord().getX(),
                            a.getCoord().getY()
                    );
                    writer.println(line);
                }

                writer.flush();
            }
        }


    }





