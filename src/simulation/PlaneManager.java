package simulation;

import logic.AirportTrafficManager;
import model.AirPlane;
import model.Flight;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class PlaneManager {

    private final List<AirPlane> activePlanes;
    private final AirportTrafficManager manager;

    public PlaneManager(AirportTrafficManager manager) {
        this.manager = manager;
        this.activePlanes = new ArrayList<>();
    }


    public synchronized void addActiveAirplane(Flight flight, int currentTime) {
        activePlanes.add(new AirPlane(flight, currentTime));
    }


    public synchronized void updateAllPlanes(long currentTime) {
        Iterator<AirPlane> iterator = activePlanes.iterator();
        final int deltaTime = 1;

        while (iterator.hasNext()) {
            AirPlane plane = iterator.next();

            if (plane.hasArrived()) {
                iterator.remove();
                continue;
            }
            if(plane.getArrivalAirport().isBlocked())
                plane.redirectFlight(manager.getClosest(plane.getArrivalAirport()));
            plane.update(deltaTime);
        }
    }

    public synchronized List<AirPlane> getActivePlanes() {
        return new ArrayList<>(activePlanes);
    }

    public synchronized void reset() {
        activePlanes.clear();
    }
}