package simulation;

import model.AirPlane;
import model.Flight;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class PlaneManager {

    private final List<AirPlane> activePlanes;

    public PlaneManager() {
        this.activePlanes = new ArrayList<>();
    }


    public synchronized void addActiveAirplane(Flight flight, int currentTime) {
        activePlanes.add(new AirPlane(flight, currentTime));
    }


    public synchronized void updateAllPlanes(long currentTime) {
        Iterator<AirPlane> iterator = activePlanes.iterator();
        final int deltaTime = 2;

        while (iterator.hasNext()) {
            AirPlane plane = iterator.next();

            if (plane.hasArrived()) {
                iterator.remove();
                continue;
            }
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