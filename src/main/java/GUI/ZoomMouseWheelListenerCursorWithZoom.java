package GUI;


import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.geom.Point2D;

import org.jxmapviewer.JXMapViewer;

public class ZoomMouseWheelListenerCursorWithZoom implements MouseWheelListener{
    private JXMapViewer viewer;
    private int minimalZoom = 0; // Minimum zoom level
    private int maximumZoom = 19; // Maximum zoom level
    
    /**
     * @param viewer the jxmapviewer
     * @param minimalZoom the jxmapviewer
     * @param MaximumZoom the jxmapviewer
     */
    public ZoomMouseWheelListenerCursorWithZoom(JXMapViewer viewer, int minimalZoom, int maximumZoom){
        this.viewer = viewer;
        this.minimalZoom = minimalZoom;
        this.maximumZoom = maximumZoom;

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

        double x = center.getX() + dx * (dzw - 1);
        double y = center.getY() + dy * (dzh - 1);

        viewer.setCenter(new Point2D.Double(x, y));
    }
}
