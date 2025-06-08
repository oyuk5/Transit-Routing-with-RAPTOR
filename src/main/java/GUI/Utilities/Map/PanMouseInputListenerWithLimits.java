package GUI.Utilities.Map;

import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactory;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;

import javax.swing.SwingUtilities;
import javax.swing.event.MouseInputAdapter;

import org.jxmapviewer.JXMapViewer;
public class PanMouseInputListenerWithLimits extends MouseInputAdapter {

    private GeoPosition minPoint;
    private GeoPosition maxPoint;
    private Point prev;
    private JXMapViewer viewer;
    private Cursor priorCursor;

    public PanMouseInputListenerWithLimits(JXMapViewer mapViewer, GeoPosition minPoint, GeoPosition maxPoint) {
        this.viewer = mapViewer;
        this.minPoint = minPoint;
        this.maxPoint = maxPoint;
    }

    @Override
    public void mousePressed(MouseEvent evt)
    {
        if (!SwingUtilities.isLeftMouseButton(evt))
            return;
        if (!viewer.isPanningEnabled())
            return;
        
        prev = evt.getPoint();
        priorCursor = viewer.getCursor();
        viewer.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
    }

    @Override
    public void mouseDragged(MouseEvent evt)
    {
        if (!SwingUtilities.isLeftMouseButton(evt))
            return;
        if (!viewer.isPanningEnabled())
            return;
        
        Point current = evt.getPoint();
        double x = viewer.getCenter().getX();
        double y = viewer.getCenter().getY();
        double dx = 0;
        double dy = 0;

        if(prev != null){
                dx = prev.x - current.x;
                dy = prev.y - current.y;
        }
        
        Dimension size = viewer.getSize();
        TileFactory tileFactory = viewer.getTileFactory();
        int zoom = viewer.getZoom();
            // Current center in pixel coords
            Point2D centerPixel = tileFactory.geoToPixel(viewer.getCenterPosition(), zoom);
            Point2D newCenterPixel = new Point2D.Double(centerPixel.getX() + dx, centerPixel.getY() + dy);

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
            x = newCenterPixel.getX();
            y = newCenterPixel.getY();



        int maxHeight = (int) (viewer.getTileFactory().getMapSize(viewer.getZoom()).getHeight() * viewer
                .getTileFactory().getTileSize(viewer.getZoom()));
        if (y > maxHeight)
        {
            y = maxHeight;
        }

        prev = current;
        viewer.setCenter(new Point2D.Double(x, y));
        viewer.repaint();
    }

    

    @Override
    public void mouseReleased(MouseEvent evt)
    {
        if (!SwingUtilities.isLeftMouseButton(evt))
            return;

        prev = null;
        viewer.setCursor(priorCursor);
    }
}

