package GUI.MainPanels;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.HashSet;
import java.util.Set;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.OverlayLayout;
import javax.swing.event.MouseInputListener;
import javax.swing.JButton;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

import GUI.SubPanels.ControlPanel;
import GUI.Utilities.ClickMapAdapter;
import GUI.Utilities.CustomOfflineFactoryInfo;
import GUI.Utilities.DatabaseAdapterGUI;
import GUI.Utilities.MediatorGUI;
import GUI.Utilities.PanMouseInputListenerWithLimits;
import GUI.Utilities.ZoomMouseWheelListenerCursorWithLimits;
import models.Stop;
import org.jxmapviewer.viewer.WaypointPainter;

public class MapWindow
{

    private MediatorGUI mediator = new MediatorGUI();
    private Set<DefaultWaypoint> waypoints = new HashSet<>();
    private WaypointPainter<DefaultWaypoint> waypointPainter;
    private DefaultWaypoint startWaypoint;
    private DefaultWaypoint endWaypoint;    //54.57716, 25.04569
    //54.82865, 25.5165
    private GeoPosition minPoint = new GeoPosition(54.57216, 25.04069); // Minimum point
    private GeoPosition maxPoint = new GeoPosition(54.83365, 25.5215); // Maximum point

    private GeoPosition startPosition = new GeoPosition(54.702905, 25.281095); // Vilnius
    private int startZoom = 7; // Initial zoom level

    public void initGUI(){
        // Setup JXMapViewer
        JXMapViewer mapViewer = new JXMapViewer();
        mapViewer.setLayout(new BorderLayout());

        DatabaseAdapterGUI databaseAdapter = new DatabaseAdapterGUI();
        mediator.setDatabase(databaseAdapter);

        mediator.setMapViewer(mapViewer);
        waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(waypoints);
        mapViewer.setOverlayPainter(waypointPainter);

        TileFactoryInfo osmInfo = new CustomOfflineFactoryInfo("Vilnius map", "jar:file:vilnius128.zip!");
        //TileFactoryInfo osmInfo = new OSMTileFactoryInfo();
        DefaultTileFactory osmFactory = new DefaultTileFactory(osmInfo);
        mapViewer.setTileFactory(osmFactory);
        
        //MouseInputListener mia = new PanMouseInputListener(mapViewer);
        MouseInputListener mia = new PanMouseInputListenerWithLimits(mapViewer, minPoint, maxPoint);
        mapViewer.addMouseListener(mia);
        mapViewer.addMouseMotionListener(mia);
        //mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursorWithZoom(mapViewer, 3, 8));
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursorWithLimits(mapViewer, 3, 7, minPoint, maxPoint));

        ClickMapAdapter cma = new ClickMapAdapter(mapViewer);
        mapViewer.addMouseListener(cma);
        cma.setMapWindow(this);  

        mediator.setClickMapAdapter(cma);

        JPanel controlPanel = new ControlPanel(mediator);
        
        JFrame frame = new JFrame("RoutePlanner GUI");
        frame.setLayout(new BorderLayout());
        frame.add(controlPanel, BorderLayout.WEST);
        frame.add(mapViewer, BorderLayout.CENTER);
        frame.setSize(900, 700);
        frame.setMinimumSize(frame.getSize());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        /* 
        HashSet<GeoPosition> geoPositions = new HashSet<>();
        geoPositions.add(minPoint);
        geoPositions.add(maxPoint);

        mapViewer.zoomToBestFit(geoPositions, 1);
        
        startZoom = mapViewer.getZoom();
        startPosition = mapViewer.getCenterPosition();
        */
        mapViewer.setZoom(startZoom);
        mapViewer.setAddressLocation(startPosition);

        //adrawWaypoints(mediator);
    }

    private void setBounds(MediatorGUI mediator) {
        // Set the bounds of the map viewer to the specified coordinates
        JXMapViewer mapViewer = mediator.getMapViewer();
        mapViewer.addPropertyChangeListener("centerPosition", evt -> {
            GeoPosition center = mapViewer.getCenterPosition();
        
            double lat = Math.min(Math.max(center.getLatitude(), minPoint.getLatitude()), maxPoint.getLatitude());
            double lon = Math.min(Math.max(center.getLongitude(), minPoint.getLongitude()), maxPoint.getLongitude());
        
            if (lat != center.getLatitude() || lon != center.getLongitude()) {
                mapViewer.setCenterPosition(new GeoPosition(lat, lon));
            }
        });
    }
    private void drawWaypoints(MediatorGUI mediator){
        JXMapViewer mapViewer = mediator.getMapViewer();
        List<Stop> allStops = null;
        try {
            allStops = mediator.getDatabase().getStops();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<GeoPosition> geoPositionsList = new ArrayList<>();
        for (Stop stop : allStops) {
            geoPositionsList.add(new GeoPosition(stop.getCoordinates().getLatitude(), stop.getCoordinates().getLongitude()));
        }
        Set<Waypoint> waypoints = new HashSet<Waypoint>();
        for (GeoPosition geoPosition : geoPositionsList) {
            waypoints.add(new DefaultWaypoint(geoPosition));
        }
        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<Waypoint>();
        waypointPainter.setWaypoints(waypoints);

        // Create a compound painter that uses both the route-painter and the waypoint-painter
        List<Painter<JXMapViewer>> painters = new ArrayList<Painter<JXMapViewer>>();
        painters.add(waypointPainter);

        CompoundPainter<JXMapViewer> painter = new CompoundPainter<JXMapViewer>(painters);
        mapViewer.setOverlayPainter(painter);
    }

    public void updateWaypoint(GeoPosition position, boolean isStart) {
        DefaultWaypoint waypoint = new DefaultWaypoint(position);
        
        if (isStart) {
            if (startWaypoint != null) {
                waypoints.remove(startWaypoint);
            }
            startWaypoint = waypoint;
        } else {
            if (endWaypoint != null) {
                waypoints.remove(endWaypoint);
            }
            endWaypoint = waypoint;
        }
        
        waypoints.add(waypoint);
        waypointPainter.setWaypoints(waypoints);
        mediator.getMapViewer().repaint();
    }

    public DefaultWaypoint getStartWaypoint() {
        return startWaypoint;
    }

    public DefaultWaypoint getEndWaypoint() {
        return endWaypoint;
    }

}
