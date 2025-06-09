package GUI.Utilities.Waypoint;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.WaypointPainter;

import GUI.Utilities.MediatorGUI;

import GUI.Utilities.Waypoint.MyWaypoint;

import GUI.Utilities.Waypoint.MyWaypointRenderer;

public class OverlayController {

    public class NullPainter implements Painter<JXMapViewer> {

        @Override
        public void paint(Graphics2D g, JXMapViewer object, int width, int height) {
            
        }
    }

    private Map<String, MyWaypoint> waypointDictionary ;
    private List<Painter<JXMapViewer>> additionalPainter;
    private MediatorGUI mediator;

    public OverlayController(MediatorGUI mediator){
        this.mediator = mediator;
        waypointDictionary = new HashMap<>();
        additionalPainter = new ArrayList<>();
    }

    public void addWaypointWIthoutUpdate(String stopId, MyWaypoint newWaypoint){
        waypointDictionary.put(stopId, newWaypoint);
    }

    public void addWaypoint(String stopId, MyWaypoint newWaypoint){
        waypointDictionary.put(stopId, newWaypoint);
        updateOverlayPainter();
    }

    public void clearWaypoints(){
        waypointDictionary.clear();
        updateOverlayPainter();
    }

    public void setWaypoints(Map<String, MyWaypoint> dict){
        waypointDictionary = new HashMap<>(dict);
        updateOverlayPainter();
    }

    public Map<String, MyWaypoint> getWaypoints(){
        return waypointDictionary;
    }

    public void clearAdditionalPainters(){
        additionalPainter = new ArrayList<>();
        updateOverlayPainter();
    }

    public void setAdditionalPainter(Painter<JXMapViewer> newAdditionPainter){
        clearAdditionalPainters();
        additionalPainter.add(newAdditionPainter);
        updateOverlayPainter();
    }

    public void addAdditionalPainter(Painter<JXMapViewer> newAdditionPainter){
        additionalPainter.add(newAdditionPainter);
        updateOverlayPainter();
    }
    public void addAdditionalPainterwithoutUpdate(Painter<JXMapViewer> newAdditionPainter){
        additionalPainter.add(newAdditionPainter);
    }

    public List<Painter<JXMapViewer>> getAdditionalPainter(){
        return additionalPainter;
    }

    public void clearOverlayPainter(){
        waypointDictionary.clear();
        clearAdditionalPainters();
    }

    public void updateOverlayPainter(){

        // Create a new list to combine additional painters and the waypoint painter
        List<Painter<JXMapViewer>> painters = new ArrayList<>(additionalPainter);

        WaypointPainter<MyWaypoint> waypointPainter = new WaypointPainter<>();
        waypointPainter.setRenderer(new MyWaypointRenderer());
        waypointPainter.setWaypoints(new java.util.HashSet<>(waypointDictionary.values()));
        painters.add(waypointPainter);

        CompoundPainter<JXMapViewer> overlayPainter = new CompoundPainter<>(painters);
        mediator.getMapViewer().setOverlayPainter(overlayPainter);
        mediator.getMapViewer().repaint();
    }
}
