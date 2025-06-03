package GUI.Utilities;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;

import GUI.MainPanels.MapWindow;
import Models.Coordinates;

public class ClickMapAdapter extends MouseAdapter {
    private JXMapViewer mapViewer;
    private MapClickListener mapClickListener = null;
    private MapWindow mapWindow;
    private boolean isSettingStart = true;  

    public ClickMapAdapter(JXMapViewer mapViewer) {
        this.mapViewer = mapViewer;
    }

    public void setMapWindow(MapWindow mapWindow) {
        this.mapWindow = mapWindow;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) { 
            GeoPosition geoPosition = mapViewer.convertPointToGeoPosition(e.getPoint());
            
            if (mapWindow != null) {
                mapWindow.updateWaypoint(geoPosition, isSettingStart);
                isSettingStart = !isSettingStart; 
            }

            if (mapClickListener != null) {
                double latitude = geoPosition.getLatitude();
                double longitude = geoPosition.getLongitude();

                Coordinates coordinates = new Coordinates(latitude, longitude);
                mapClickListener.recieveCoordinates(coordinates);
                //removeMapClickListener();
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
}
