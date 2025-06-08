package GUI.Utilities.Map;

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;

import GUI.MainPanels.MapWindow;
import GUI.Utilities.MediatorGUI;
import GUI.Utilities.Waypoint.MyWaypoint;
import Models.Coordinates;

public class ClickMapAdapter extends MouseAdapter {
    private MapClickListener mapClickListener = null;
    private MediatorGUI mediator;

    public ClickMapAdapter(MediatorGUI mediator) {
        this.mediator = mediator;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) { 
            
            JXMapViewer mapViewer = mediator.getMapViewer();
            GeoPosition geoPosition = mapViewer.convertPointToGeoPosition(e.getPoint());
            
            if (mapViewer != null) {
                if (mapClickListener != null) {
                    double latitude = geoPosition.getLatitude();
                    double longitude = geoPosition.getLongitude();

                    Coordinates coordinates = new Coordinates(latitude, longitude);
                    mapClickListener.recieveCoordinates(coordinates);
                    drawWaypoint(coordinates, mapClickListener.getNameListener());
                    removeMapClickListener();
                }
            }
            removeMapClickListener();
        }
    }

    public void setMapClickListener(MapClickListener mapClickListener) {
        this.mapClickListener = mapClickListener;
    }

    public void removeMapClickListener() {
        this.mapClickListener = null;
    }

    private void drawWaypoint(Coordinates coordinate, String name){
        if(name == "start"){
            mediator.getController().addWaypoint(name, new MyWaypoint(coordinate, Color.YELLOW));
        } else if (name == "end"){
            mediator.getController().addWaypoint(name, new MyWaypoint(coordinate, Color.RED));
        } else {
            mediator.getController().addWaypoint(name, new MyWaypoint(coordinate));
        }
        
    }
}
