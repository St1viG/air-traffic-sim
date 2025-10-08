package simulation;

import model.AirPlane;
import model.Coordinates;
import model.Flight;

import java.awt.*;
import java.util.*;
import java.util.List;

public class PlaneManager {

    private final List<AirPlane> activePlanes;

    public PlaneManager() {
        this.activePlanes = new ArrayList<>();
    }

    public synchronized void addActiveAirplane(Flight flight, int currentTime) {
        activePlanes.add(new AirPlane(flight, currentTime));
    }

    public interface CoordinateConverter {
        Point convert(Coordinates coord);
    }
    public synchronized void updateAllPlanes(long currentTime, CoordinateConverter converter) {
        Iterator<AirPlane> iterator = activePlanes.iterator();

        while (iterator.hasNext()) {
            AirPlane plane = iterator.next();
            long timeSinceTakeoff = currentTime - plane.getTakeoffMins();

            if (plane.hasArrived()) {
                iterator.remove();
                continue;
            }


            Point P_start = converter.convert(plane.getFlight().getDepartureIATA().getCoord());
            Point P_end = converter.convert(plane.getFlight().getArrivalIATA().getCoord());


            double duration = plane.getFlight().getFlightDuration();
            double progress = (double)timeSinceTakeoff / duration;

            if (progress > 1.0) { progress = 1.0; } // Clamping

            int currentX = (int) (P_start.x + progress * (P_end.x - P_start.x));
            int currentY = (int) (P_start.y + progress * (P_end.y - P_start.y));

            plane.updatePosition((int)timeSinceTakeoff, new Point(currentX, currentY));
        }
    }

    public List<AirPlane> getActivePlanes() { return activePlanes; }

    public synchronized void reset() {
        activePlanes.clear();
    }
}