package GUI.MainPanels;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;
import javax.swing.plaf.ComponentInputMapUIResource;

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
import GUI.Utilities.RoutePainter;
import GUI.Utilities.ZoomMouseWheelListenerCursorWithLimits;
import Models.Coordinates;
import RoutingAlgorithm.RaptorBuild;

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

    public void initGUI(boolean isOnline){
        // Setup JXMapViewer
        JXMapViewer mapViewer = new JXMapViewer();
        mapViewer.setLayout(new BorderLayout());

        DatabaseAdapterGUI databaseAdapter = new DatabaseAdapterGUI();
        mediator.setDatabase(databaseAdapter);

        try {
            mediator.setRaptorBuild(new RaptorBuild());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mapViewer,
                "Error loading data to local memory",
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }

        if(isOnline){
            Coordinates minCoord = null, maxCoord = null;
            try {
                minCoord = databaseAdapter.getMinimumCoordinates();
                maxCoord = databaseAdapter.getMaximumCoordinates();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(mapViewer,
                "Error finding minimum and maximum point",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            }
            minPoint = new GeoPosition(minCoord.getLatitude() - 0.05, (minCoord.getLongitude() - 0.05));
            maxPoint = new GeoPosition(maxCoord.getLatitude() + 0.05, (maxCoord.getLongitude() + 0.05));
            startPosition = new GeoPosition((minCoord.getLatitude()+maxCoord.getLatitude())/2, (minCoord.getLongitude()+maxCoord.getLongitude())/2);
        }

        mediator.setMapViewer(mapViewer);
        waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(waypoints);
        mapViewer.setOverlayPainter(waypointPainter);

        TileFactoryInfo osmInfo;
        if (isOnline) {
            osmInfo = new OSMTileFactoryInfo();
        } else {
            osmInfo = new CustomOfflineFactoryInfo("Vilnius map", "jar:file:vilnius128.zip!");
        }
       
        
        DefaultTileFactory osmFactory = new DefaultTileFactory(osmInfo);
        mapViewer.setTileFactory(osmFactory);
        
        MouseInputListener mia;
        if(isOnline){
            mia = new PanMouseInputListener(mapViewer); 
        } else {
            mia = new PanMouseInputListenerWithLimits(mapViewer, minPoint, maxPoint);
        }
       
        mapViewer.addMouseListener(mia);
        mapViewer.addMouseMotionListener(mia);
        if(isOnline){
           mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursor(mapViewer));
        } else {
            mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursorWithLimits(mapViewer, 3, 7, minPoint, maxPoint));
        }
        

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
        if(isOnline){
            HashSet<GeoPosition> geoPositions = new HashSet<>();
            geoPositions.add(minPoint);
            geoPositions.add(maxPoint);

            mapViewer.zoomToBestFit(geoPositions, 1);
            
            startZoom = mapViewer.getZoom();
            startPosition = mapViewer.getCenterPosition();
        } else {
            mapViewer.setZoom(startZoom);
            mapViewer.setAddressLocation(startPosition);
        }

        //drawWaypoints(mediator);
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
