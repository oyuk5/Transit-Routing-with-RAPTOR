package GUI.Utilities.Modelliing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;

import GUI.Utilities.MediatorGUI;
import Models.Coordinates;

public class DotPainter implements Painter<JXMapViewer> {

    private Coordinates coord;
    private JXMapViewer mapViewer;

    public DotPainter(Coordinates coord, MediatorGUI mediator){
        this.coord = coord;
        this.mapViewer = mediator.getMapViewer();
    }

    
    public void paint(Graphics2D g, JXMapViewer object, int width, int height) {
        g.setColor(new Color(50, 50, 200, 100));  // semi-transparent blue

        GeoPosition pos = new GeoPosition(coord.getLatitude(), coord.getLongitude());

        Point2D worldPos = mapViewer.getTileFactory().geoToPixel(pos, mapViewer.getZoom());
        Point viewportTopLeft = mapViewer.getViewportBounds().getLocation();

        int x = (int)(worldPos.getX() - viewportTopLeft.x);
        int y = (int)(worldPos.getY() - viewportTopLeft.y);

        
        g.fillRect(x, y, 10, 10);
        
       
    }

}
