package logic;

import java.awt.Point;
import model.Coordinates;

public interface CoordinateConverter {
    Point convert(Coordinates coord);
}