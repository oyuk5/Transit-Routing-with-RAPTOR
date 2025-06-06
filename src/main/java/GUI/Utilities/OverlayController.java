package GUI.Utilities;

import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.WaypointPainter;

public class OverlayController {

    public class NullPainter implements Painter<JXMapViewer> {

        @Override
        public void paint(Graphics2D g, JXMapViewer object, int width, int height) {
            
        }
    }

    private Map<String, MyWaypoint> waypointDictionary ;
    private Painter<JXMapViewer> additionalPainter;
    private MediatorGUI mediator;

    public OverlayController(MediatorGUI mediator){
        this.mediator = mediator;
        waypointDictionary = new HashMap<>();
        additionalPainter = new NullPainter();
    }


    public void addWaypoint(String stopId, MyWaypoint neWaypoint){
        waypointDictionary.put(stopId, neWaypoint);
        updateOverlayPainter();
    }

    public void clearWaypoint(String stopId){
        waypointDictionary.remove(stopId);
        updateOverlayPainter();
    }

    public void setAdditionalPainter(Painter<JXMapViewer> newAdditionPainter){
        additionalPainter = newAdditionPainter;
        updateOverlayPainter();
    }

    public Painter<JXMapViewer> getAdditionalPainter(){
        return additionalPainter;
    }

    public void clearOverlayPainter(){
        waypointDictionary.clear();
        additionalPainter = new NullPainter();
        updateOverlayPainter();
    }

    private void updateOverlayPainter(){

        List<Painter<JXMapViewer>> painters = new ArrayList<Painter<JXMapViewer>>();
        painters.add(additionalPainter);

        WaypointPainter<MyWaypoint> waypointPainter = new WaypointPainter<MyWaypoint>();
        waypointPainter.setRenderer(new MyWaypointRenderer());
        waypointPainter.setWaypoints(new java.util.HashSet<>(waypointDictionary.values()));
        painters.add(waypointPainter);

        CompoundPainter<JXMapViewer> overlayPainter = new CompoundPainter<>(painters);
        mediator.getMapViewer().setOverlayPainter(overlayPainter);
        mediator.getMapViewer().repaint();
    }
}
