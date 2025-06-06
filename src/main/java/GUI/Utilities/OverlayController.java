package GUI.Utilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

public class OverlayController {

    private Map<String, Waypoint> waypointDictionary ;
    private Painter additionalPainter = null;
    private MediatorGUI mediator;

    public OverlayController(MediatorGUI mediator){
        this.mediator = mediator;
        waypointDictionary = new HashMap<>();
    }


    public void addWaypoint(String stopId, Waypoint neWaypoint){
        waypointDictionary.put(stopId, neWaypoint);
        updateOverlayPainter();
    }

    public void clearWaypoint(String stopId){
        waypointDictionary.remove(stopId);
        updateOverlayPainter();
    }

    public void setAdditionalPainter(Painter newAdditionPainter){
        additionalPainter = newAdditionPainter;
        updateOverlayPainter();
    }

    public Painter getAdditionalPainter(){
        return additionalPainter;
    }

    public void clearOverlayPainter(){
        waypointDictionary.clear();
        additionalPainter = null;
        updateOverlayPainter();
    }

    private void updateOverlayPainter(){

        List<Painter<JXMapViewer>> painters = new ArrayList<Painter<JXMapViewer>>();
        painters.add(additionalPainter);

        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<Waypoint>();
        waypointPainter.setWaypoints(new java.util.HashSet<>(waypointDictionary.values()));
        painters.add(waypointPainter);

        CompoundPainter<JXMapViewer> overlayPainter = new CompoundPainter<>(painters);
        mediator.getMapViewer().setOverlayPainter(overlayPainter);
        mediator.getMapViewer().repaint();
    }
}
