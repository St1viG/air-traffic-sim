package simulation;

import model.Airport;
import model.Flight;
import java.util.*;

public class Dispatcher {

    private final Map<Airport, Long> nextAvailableSlot;
    private final List<Flight> flightQueue;


    public Dispatcher() {
        this.nextAvailableSlot = new HashMap<>();
        this.flightQueue = new ArrayList<>();
    }


    public synchronized void enqueueFlight(Flight flight) {
        flightQueue.add(flight);
        flightQueue.sort(Comparator.comparingInt(Flight::getDepartureTime));
    }

    public synchronized List<Flight> checkAndDispatchFlights(long currentTime) {
        List<Flight> dispatched = new ArrayList<>();

        Iterator<Flight> iterator = flightQueue.iterator();

        while (iterator.hasNext()) {
            Flight flight = iterator.next();
            Airport airport = flight.getDepartureIATA();

            long plannedTime = flight.getDepartureTime();
            long nextSlot = nextAvailableSlot.getOrDefault(airport, 0L);

            if (plannedTime <= currentTime && currentTime >= nextSlot) {

                nextAvailableSlot.put(airport, currentTime + 10);

                dispatched.add(flight);
                iterator.remove();

            } else if (plannedTime > currentTime) {
                break;
            }
        }

        return dispatched;
    }

    public synchronized void reset() {
        nextAvailableSlot.clear();
        flightQueue.clear();
    }
}