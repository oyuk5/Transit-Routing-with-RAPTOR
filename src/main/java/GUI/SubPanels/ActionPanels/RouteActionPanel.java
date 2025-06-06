package GUI.SubPanels.ActionPanels;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;
import org.jxmapviewer.painter.Painter;


import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Route.RouteStep;
import Models.Route.RouteStepRide;
import GUI.SubPanels.ChooseCoordinatePanel;
import GUI.Utilities.DatabaseAdapterGUI;
import GUI.Utilities.MediatorGUI;
import GUI.Utilities.OverlayController;
import GUI.Utilities.RoutePainter;
import RoutingAlgorithm.RaptorBuild;

public class RouteActionPanel extends ActionPanel {
    private JLabel statusLabel;
    private RaptorBuild finder;

    public RouteActionPanel(MediatorGUI mediator) {
        super(mediator);
        finder = mediator.getRaptorBuild();
    }

    @Override
    public String getName() {
        return "Plan Route";
    }

    @Override
    public void initComponents() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        
        
        // Route Planning section
        add(Box.createVerticalStrut(20));
        
        JPanel routePanel = new JPanel();
        routePanel.setLayout(new BoxLayout(routePanel, BoxLayout.Y_AXIS));
        routePanel.setBorder(BorderFactory.createTitledBorder("Route Planning"));

        JLabel startLabel = new JLabel("Start Coordinate:");
        startLabel.setAlignmentX(LEFT_ALIGNMENT);
        routePanel.add(startLabel);

        ChooseCoordinatePanel startCoordinatePanel = new ChooseCoordinatePanel(getMediator(), "start");
        routePanel.add(startCoordinatePanel);

        routePanel.add(Box.createVerticalStrut(20));

        JLabel endLabel = new JLabel("End Coordinate:");
        endLabel.setAlignmentX(LEFT_ALIGNMENT);
        routePanel.add(endLabel);

        ChooseCoordinatePanel endCoordinatePanel = new ChooseCoordinatePanel(getMediator(), "end");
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

        timeTextField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    planRouteButton.doClick();
                }
            }
        });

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

    

    private void planRoute(Coordinates start, Coordinates end, String departureTime) {
        System.out.println("Planning route from " + start + " to " + end + " at " + departureTime);
        try {
           
            RouteResult result = finder.run(start, end, departureTime);
            System.out.println(result.toString());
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
        OverlayController overlay = mediator.getController();
        List<GeoPosition> track = new ArrayList<>();

        overlay.clearOverlayPainter();

        track.add(new GeoPosition(startingCoordinates.getLatitude(), startingCoordinates.getLongitude()));
        overlay.addWaypoint(String.valueOf(0), new DefaultWaypoint(startingCoordinates.getLatitude(), startingCoordinates.getLongitude()));
        Coordinates previousCoordinates = startingCoordinates;
        int count = 1;
        for (RouteStep step: result.getList()){
            Coordinates nextCoord = step.getTo();
            overlay.addWaypoint(String.valueOf(count), new DefaultWaypoint(nextCoord.getLatitude(), nextCoord.getLongitude()));

            if(step.getMode().equals("ride")){
                //add track marshrut
                addRideTrack(track, previousCoordinates, (RouteStepRide)step);
            }
            track.add(new GeoPosition(nextCoord.getLatitude(), nextCoord.getLongitude()));
            previousCoordinates = nextCoord;
            count++;
        }

        RoutePainter routePainter = new RoutePainter(track);

        overlay.setAdditionalPainter(routePainter);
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
