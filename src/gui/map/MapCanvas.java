package gui.map;

import logic.AirportTrafficManager;
import model.Airport;
import model.Coordinates;

import java.awt.*;
import java.util.List;

public class MapCanvas extends Canvas {
    private final List<Airport> airports;

    private Airport selectedAirport = null;
    private boolean isBlinking = false;

    public MapCanvas( AirportTrafficManager manager) {
        this.airports = manager.getAirports();

        setBackground(Color.LIGHT_GRAY);
        setPreferredSize(new Dimension(700, 700));
    }

    private Point connectToPixel(Coordinates coord){
        Dimension size = getSize();
        int width = size.width;
        int height = size.height;

        final double COORD_RANGE = 180.0;

        int px = (int) (((coord.getX() + 90.0) / COORD_RANGE) * width);

        int py = (int) (height - (((coord.getY() + 90.0) / COORD_RANGE) * height));

        int margin = 5;
        px = px < margin ? margin : Math.min(px, width - margin);
        py = py < margin ? margin : Math.min(py, height - margin);

        return new Point(px, py);
    }

    @Override
    public void paint(Graphics g) {
        if(airports == null || airports.isEmpty())
            return;

        final int AIRPORT_SIZE = 8;

        for(Airport airport : airports){
            if(!airport.isSelected()) continue;

            Point p = connectToPixel(airport.getCoord());
            int x = p.x - AIRPORT_SIZE / 2;
            int y = p.y - AIRPORT_SIZE / 2;

            if(airport.equals(selectedAirport)){
                if(isBlinking){
                    g.setColor(Color.RED);
                }else{
                    g.setColor(Color.DARK_GRAY);
                }
            } else {
                g.setColor(Color.DARK_GRAY);
            }
            g.fillRect(x, y, AIRPORT_SIZE, AIRPORT_SIZE);

            g.setColor(Color.BLACK);
            g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 10));
            if(x <= 85)
                g.drawString(airport.getIATA(), x + AIRPORT_SIZE + 2, y + AIRPORT_SIZE);
            else
                g.drawString(airport.getIATA(), x - AIRPORT_SIZE - 2, y);
        }
    }


    public Airport getAirportIATA(int clickX, int clickY){
        for(Airport airport: airports){
            if(!airport.isSelected()) continue;

            Point p = connectToPixel(airport.getCoord());
            int x = p.x;
            int y = p.y;

            int tolerance = 10;
            if(clickX >= x - tolerance && clickX <= x + tolerance && clickY >= y - tolerance  && clickY <= y + tolerance){
                return airport;
            }
        }
        return null;
    }

    public boolean isBlinking() {
        return isBlinking;
    }


    public Airport getSelectedAirport(){
        return this.selectedAirport;
    }

    public void setSelectedAirport(Airport selectedAirport){
        this.selectedAirport = selectedAirport;
    }

    public void setBlinking(boolean isBlinking){
        this.isBlinking = isBlinking;
    }

}
