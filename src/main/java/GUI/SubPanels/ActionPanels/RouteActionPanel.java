package GUI.SubPanels.ActionPanels;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.io.File;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.event.MouseInputListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;
import org.jxmapviewer.painter.Painter;


import models.Coordinates;
import models.RouteResult;
import models.RouteStep;
import models.RouteStepRide;
import DB.DBManager;
import DB.ZipToDatabase;
import GUI.SubPanels.ChooseCoordinatePanel;
import GUI.Utilities.DatabaseAdapterGUI;
import GUI.Utilities.MediatorGUI;
import GUI.Utilities.RoutePainter;
import Trips.FindTrips;

import javax.smartcardio.Card;

public class RouteActionPanel extends ActionPanel {
    private JLabel statusLabel;

    public RouteActionPanel(MediatorGUI mediator) {
        super(mediator);
    }

    @Override
    public String getName() {
        return "Plan Route";
    }

    @Override
    public void initComponents() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        
        // Add GTFS Import section
        add(Box.createVerticalStrut(20));
        
        JPanel gtfsPanel = new JPanel();
        gtfsPanel.setLayout(new BoxLayout(gtfsPanel, BoxLayout.Y_AXIS));
        gtfsPanel.setBorder(BorderFactory.createTitledBorder("GTFS Data Import"));
        
        JButton importButton = new JButton("Import GTFS Data");
        importButton.setAlignmentX(LEFT_ALIGNMENT);
        importButton.addActionListener(e -> importGTFSData());
        gtfsPanel.add(importButton);
        
        statusLabel = new JLabel("No GTFS data loaded");
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);
        gtfsPanel.add(Box.createVerticalStrut(5));
        gtfsPanel.add(statusLabel);
        
        add(gtfsPanel);
        
        // Route Planning section
        add(Box.createVerticalStrut(20));
        
        JPanel routePanel = new JPanel();
        routePanel.setLayout(new BoxLayout(routePanel, BoxLayout.Y_AXIS));
        routePanel.setBorder(BorderFactory.createTitledBorder("Route Planning"));

        JLabel startLabel = new JLabel("Start Coordinate:");
        startLabel.setAlignmentX(LEFT_ALIGNMENT);
        routePanel.add(startLabel);

        ChooseCoordinatePanel startCoordinatePanel = new ChooseCoordinatePanel(getMediator());
        routePanel.add(startCoordinatePanel);

        routePanel.add(Box.createVerticalStrut(20));

        JLabel endLabel = new JLabel("End Coordinate:");
        endLabel.setAlignmentX(LEFT_ALIGNMENT);
        routePanel.add(endLabel);

        ChooseCoordinatePanel endCoordinatePanel = new ChooseCoordinatePanel(getMediator());
        routePanel.add(endCoordinatePanel);

        add(Box.createVerticalStrut(10)); // spacing

        
        JLabel timeLabel = new JLabel("Departure time:");
        timeLabel.setAlignmentX(LEFT_ALIGNMENT);
        routePanel.add(timeLabel);

        
        JTextField timeTextField = new JTextField(15);
        timeTextField.setMaximumSize(timeTextField.getPreferredSize());
        timeTextField.setAlignmentX(LEFT_ALIGNMENT);
        routePanel.add(timeTextField);

        routePanel.add(Box.createVerticalStrut(20));

        JButton planRouteButton = new JButton("Plan Route");
        planRouteButton.setAlignmentX(LEFT_ALIGNMENT);
        planRouteButton.addActionListener(e -> {
            Coordinates startCoordinates = startCoordinatePanel.getCoordinates();
            Coordinates endCoordinates = endCoordinatePanel.getCoordinates();
            String timeString = timeTextField.getText();
            if(startCoordinates == null || endCoordinates == null) {
                showError("Please select valid coordinates.");
            } if(!checkTime(timeString)){
                showError("Time needs to be in XX:XX format");
            } else {
                String modifiedTimeString = timeString + ":00";
                planRoute(startCoordinates, endCoordinates, modifiedTimeString);
            }
        });
        routePanel.add(planRouteButton);
        
        add(routePanel);
    }

    private void importGTFSData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select GTFS Data File");
        fileChooser.setFileFilter(new FileNameExtensionFilter("ZIP files", "zip"));
        fileChooser.setCurrentDirectory(new File("."));
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            statusLabel.setText("Importing GTFS data...");
            
            // Run the import in a background thread to keep UI responsive
            new Thread(() -> {
                try {
                    DBManager db = new DBManager();
                    db.clearDataInAllTables(db.connect());
                    new ZipToDatabase(selectedFile.getAbsolutePath());
                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("GTFS data imported successfully!");
                        JOptionPane.showMessageDialog(this,
                            "GTFS data has been successfully imported.",
                            "Import Successful",
                            JOptionPane.INFORMATION_MESSAGE);
                    });
                } catch (SQLException ex) {
                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("Failed to import GTFS data");
                        showError("Failed to import GTFS data: " + ex.getMessage());
                    });
                } catch (Exception e){
                    SwingUtilities.invokeLater(() -> {
                        statusLabel.setText("Failed to import GTFS data");
                        showError("NonSQL error: " + e.getMessage());
                    });
                }
            }).start();
        }
    }

    private void planRoute(Coordinates start, Coordinates end, String departureTime) {
        System.out.println("Planning route from " + start + " to " + end + " at " + departureTime);
        try {
            FindTrips finder = new FindTrips();
            RouteResult result = finder.run(start, end, departureTime);
            drawRoute(start, result);
        } catch (Exception e) {
            showError("Error planning route: " + e.getMessage());
        }
    }
    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }

    private boolean checkTime(String time){
        String[] splitTimes = time.split(":");
        if (splitTimes.length!=2) {
            return false;
        }
        try {
            int hours = Integer.parseInt(splitTimes[0]);
            int min = Integer.parseInt(splitTimes[1]);
            if(!(hours>=0&&hours<24)){
                return false;
            }
            if(!(min>=0&&min<60)){
                return false;
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    @Override
    public void clearComponents() {
        statusLabel.setText("No GTFS data loaded");
    }


    public void drawRoute(Coordinates startingCoordinates, RouteResult result){
        MediatorGUI mediator = getMediator();
        JXMapViewer map = mediator.getMapViewer();
        List<GeoPosition> track = new ArrayList<>();
        Set<Waypoint> waypoints = new HashSet<>();

        track.add(new GeoPosition(startingCoordinates.getLatitude(), startingCoordinates.getLongitude()));
        waypoints.add(new DefaultWaypoint(startingCoordinates.getLatitude(), startingCoordinates.getLongitude()));
        Coordinates previousCoordinates = startingCoordinates;

        for (RouteStep step: result.getList()){
            Coordinates nextCoord = step.getTo();
            waypoints.add(new DefaultWaypoint(nextCoord.getLatitude(), nextCoord.getLongitude()));


            if(step.getMode().equals("ride")){
                //add track marshrut
                addRideTrack(track, previousCoordinates, (RouteStepRide)step);
            }
            track.add(new GeoPosition(nextCoord.getLatitude(), nextCoord.getLongitude()));
            previousCoordinates = nextCoord;
        }

        RoutePainter routePainter = new RoutePainter(track);

        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<Waypoint>();
        waypointPainter.setWaypoints(waypoints);

        // Create a compound painter that uses both the route-painter and the waypoint-painter
        List<Painter<JXMapViewer>> painters = new ArrayList<Painter<JXMapViewer>>();
        painters.add(routePainter);
        painters.add(waypointPainter);

        CompoundPainter<JXMapViewer> painter = new CompoundPainter<>(painters);
        map.setOverlayPainter(painter);
        map.repaint();
    }

    private void addRideTrack(List<GeoPosition> track, Coordinates start, RouteStepRide step){
        DatabaseAdapterGUI database = getMediator().getDatabase();
        Coordinates finish = step.getTo();
        String trackId = step.getTripId();
        List<Coordinates> coordinates = database.getCoordinatesOnRoute(trackId, start, finish);
        for(Coordinates coord: coordinates){
            track.add(new GeoPosition(coord.getLatitude(), coord.getLongitude()));
        }

    }
}
