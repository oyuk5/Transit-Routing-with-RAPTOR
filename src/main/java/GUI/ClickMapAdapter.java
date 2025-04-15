package GUI;

import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import models.Coordinates;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;

import javax.smartcardio.Card;
import javax.swing.Box;
import javax.swing.BoxLayout;


public class ClickMapAdapter extends MouseAdapter {


    private JXMapViewer mapViewer;
    private MapClickListener mapClickListener = null;


    public ClickMapAdapter(JXMapViewer mapViewer) {
        this.mapViewer = mapViewer;
    }

    
    @Override
    public void mouseClicked(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON3) { // Right click
            if(mapClickListener != null) {
                GeoPosition geoPosition = mapViewer.convertPointToGeoPosition(e.getPoint());
                double latitude = geoPosition.getLatitude();
                double longitude = geoPosition.getLongitude();

                // Create a Coordinates object and set it to the text fields
                Coordinates coordinates = new Coordinates(latitude, longitude);
                mapClickListener.recieveCoordinates(coordinates);
                removeMapClickListener();
            }
        }
    }

    public void setMapClickListener(MapClickListener mapClickListener) {
        this.mapClickListener = mapClickListener;
    }
    public void removeMapClickListener() {
        this.mapClickListener = null;
    }
}
