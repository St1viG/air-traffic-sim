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

    /**
     * Jednostavnija metoda za dodavanje aviona. Ne zahteva više konverter.
     */
    public synchronized void addActiveAirplane(Flight flight, int currentTime) {
        activePlanes.add(new AirPlane(flight, currentTime));
    }

    /**
     * Jednostavnija metoda za ažuriranje. Ne zahteva konverter i samo
     * poziva 'update' metodu na svakom avionu.
     */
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

    /**
     * Vraća kopiju liste aktivnih aviona radi bezbednosti pri radu sa nitima.
     * Ovo sprečava ConcurrentModificationException.
     */
    public synchronized List<AirPlane> getActivePlanes() {
        return new ArrayList<>(activePlanes);
    }

    public synchronized void reset() {
        activePlanes.clear();
    }
}