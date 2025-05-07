package GUI;

import java.awt.BorderLayout;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactoryInfo;
import org.jxmapviewer.viewer.WaypointPainter;

public class MapWindow
{

    private MediatorGUI mediator = new MediatorGUI();
    private Set<DefaultWaypoint> waypoints = new HashSet<>();
    private WaypointPainter<DefaultWaypoint> waypointPainter;
    private DefaultWaypoint startWaypoint;
    private DefaultWaypoint endWaypoint;

    public void initGUI(){
        // Setup JXMapViewer
        JXMapViewer mapViewer = new JXMapViewer();
        mapViewer.setLayout(new BorderLayout());

        DatabaseAdapterGUI databaseAdapter = new DatabaseAdapterGUI();
        mediator.setDatabase(databaseAdapter);

        mediator.setMapViewer(mapViewer);

        // Initialize waypoint painter
        waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(waypoints);
        mapViewer.setOverlayPainter(waypointPainter);

        TileFactoryInfo osmInfo = new OSMTileFactoryInfo();
        DefaultTileFactory osmFactory = new DefaultTileFactory(osmInfo);
        mapViewer.setTileFactory(osmFactory);

        GeoPosition vilnius = new GeoPosition(54.6872, 25.2797);

        // Set the focus
        mapViewer.setZoom(7);
        mapViewer.setAddressLocation(vilnius);

        // Add interactions
        MouseInputListener mia = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(mia);
        mapViewer.addMouseMotionListener(mia);
        mapViewer.addMouseWheelListener(new ZoomMouseWheelListenerCursor(mapViewer));

        ClickMapAdapter cma = new ClickMapAdapter(mapViewer);
        mapViewer.addMouseListener(cma);
        cma.setMapWindow(this);  

        mediator.setClickMapAdapter(cma);

        JPanel controlPanel = new ControlPanel(mediator);
        
        JFrame frame = new JFrame("RoutePlanner GUI");
        frame.setLayout(new BorderLayout());
        frame.add(controlPanel, BorderLayout.WEST);
        frame.add(mapViewer);
        frame.setSize(800, 600);
        frame.setMinimumSize(frame.getSize());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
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
