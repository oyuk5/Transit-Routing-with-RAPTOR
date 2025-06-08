package GUI.Utilities.Map;


import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.Point2D;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactory;

public class ZoomMouseWheelListenerCursorWithLimits implements MouseWheelListener{
    private JXMapViewer viewer;
    private int minimalZoom = 0; // Minimum zoom level
    private int maximumZoom = 19; // Maximum zoom level
    private GeoPosition minPoint;
    private GeoPosition maxPoint;
    

    public ZoomMouseWheelListenerCursorWithLimits(JXMapViewer viewer, int minimalZoom, int maximumZoom, GeoPosition minPoint, GeoPosition maxPoint){
        this.viewer = viewer;
        this.minimalZoom = minimalZoom;
        this.maximumZoom = maximumZoom;
        this.maxPoint = maxPoint;
        this.minPoint = minPoint;
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent evt)
    {
        Point current = evt.getPoint();
        Rectangle bound = viewer.getViewportBounds();
        
        double dx = current.x - bound.width / 2;
        double dy = current.y - bound.height / 2;
        
        Dimension oldMapSize = viewer.getTileFactory().getMapSize(viewer.getZoom());

        int newZoom = viewer.getZoom() + evt.getWheelRotation();
        if (newZoom < minimalZoom || newZoom > maximumZoom) {
            return; // Prevent zooming out of bounds
        }

        viewer.setZoom(viewer.getZoom() + evt.getWheelRotation());
        
        Dimension mapSize = viewer.getTileFactory().getMapSize(viewer.getZoom());

        Point2D center = viewer.getCenter();

        double dzw = (mapSize.getWidth() / oldMapSize.getWidth());
        double dzh = (mapSize.getHeight() / oldMapSize.getHeight());

        double dx2 = dx * (dzw - 1);
        double dy2 = dy * (dzh - 1);

        

        
        Dimension size = viewer.getSize();
        TileFactory tileFactory = viewer.getTileFactory();
        int zoom = viewer.getZoom();
            // Current center in pixel coords
            Point2D centerPixel = tileFactory.geoToPixel(viewer.getCenterPosition(), zoom);
            Point2D newCenterPixel = new Point2D.Double(centerPixel.getX() + dx2, centerPixel.getY() + dy2);

            // Calculate the pixel bounds of the new viewport
            double halfWidth = size.getWidth() / 2.0;
            double halfHeight = size.getHeight() / 2.0;
            double newLeftX = newCenterPixel.getX() - halfWidth;
            double newTopY = newCenterPixel.getY() - halfHeight;
            double newRightX = newCenterPixel.getX() + halfWidth;
            double newBottomY = newCenterPixel.getY() + halfHeight;

            // Convert boundary geo positions to pixel space
            Point2D topRightPixel = tileFactory.geoToPixel(maxPoint, zoom);
            Point2D bottomLeftPixel = tileFactory.geoToPixel(minPoint, zoom);

            // Enforce that entire viewport is inside bounding box
            if (newLeftX < bottomLeftPixel.getX()) {
                newCenterPixel.setLocation(bottomLeftPixel.getX() + halfWidth, newCenterPixel.getY());
            }
            if (newTopY < topRightPixel.getY()) {
                newCenterPixel.setLocation(newCenterPixel.getX(), topRightPixel.getY() + halfHeight);
            }
            if (newRightX > topRightPixel.getX()) {
                newCenterPixel.setLocation(topRightPixel.getX() - halfWidth, newCenterPixel.getY());
            }
            if (newBottomY > bottomLeftPixel.getY()) {
                newCenterPixel.setLocation(newCenterPixel.getX(), bottomLeftPixel.getY() - halfHeight);
            }

            GeoPosition newCenter = tileFactory.pixelToGeo(newCenterPixel, zoom);
            viewer.setCenterPosition(newCenter);
    }
}
