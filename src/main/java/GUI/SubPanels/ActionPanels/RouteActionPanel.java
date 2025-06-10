package GUI.SubPanels.ActionPanels;

import java.awt.Dimension;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JSpinner.DateEditor;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;

import GUI.Utilities.GUIRouteDisplayer;
import org.jxmapviewer.viewer.GeoPosition;

import GUI.SubPanels.ChooseCoordinatePanel;
import GUI.Utilities.DatabaseAdapterGUI;
import GUI.Utilities.MediatorGUI;
import GUI.Utilities.RoutePainter;
import GUI.Utilities.Waypoint.MyWaypoint;
import GUI.Utilities.Waypoint.OverlayController;
import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Route.RouteStep;
import Models.Route.RouteStepRide;
import RoutingAlgorithm.RaptorBuild;
import GUI.SubPanels.DatePicker;
import GUI.SubPanels.TimePicker;
import java.util.Date;

public class RouteActionPanel extends ActionPanel {
    private JLabel statusLabel;
    private RaptorBuild raptorBuild;
    private GUIRouteDisplayer routeDisplayer;

    public RouteActionPanel(MediatorGUI mediator) {
        super(mediator);
        raptorBuild = mediator.getRaptorBuild();
    }

    @Override
    public String getName() {
        return "Plan Route";
    }

    //GUI for all buttons related to route details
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

        DatePicker datePicker = new DatePicker();
        routePanel.add(datePicker);

        TimePicker timePicker = new TimePicker();
        routePanel.add(timePicker);

        routePanel.add(Box.createVerticalStrut(20));

        JButton planRouteButton = new JButton("Plan Route");

        planRouteButton.setAlignmentX(LEFT_ALIGNMENT);
        planRouteButton.addActionListener(e -> {
            Coordinates startCoordinates = startCoordinatePanel.getCoordinates();
            Coordinates endCoordinates = endCoordinatePanel.getCoordinates();

            if (startCoordinates == null || endCoordinates == null) {
                showError("Please select valid coordinates.");
                return;
            }

            Date selectedDate = datePicker.getSelectedDate();
            if (selectedDate == null) {
                showError("Please select a departure date.");
                return;
            }
            String dateString = new SimpleDateFormat("yyyyMMdd").format(selectedDate);

            Date selectedTime = timePicker.getSelectedTime();
            String timeString = new SimpleDateFormat("HH:mm").format(selectedTime);

            String dateTimeString = dateString + " " + timeString;

            planRoute(startCoordinates, endCoordinates, dateTimeString, routePanel);
        });
        routePanel.add(planRouteButton);

        add(routePanel);
    }
 
    //Shows steps for route as popup and in command line
    private void planRoute(Coordinates start, Coordinates end, String departureTime, JPanel routePanel) {
        System.out.println("Planning route from " + start + " to " + end + " at " + departureTime);
        try {

            RouteResult result = raptorBuild.run(start, end, departureTime);
            System.out.println(result.toString());
            drawRoute(start, result);
            JOptionPane.showMessageDialog(routePanel,
                    "<html><div style='width:500px'>" + GUIRouteDisplayer.getInstance().getFinalPath().replaceAll("\n", "<br>") + "</div></html>",
                    "Final Path",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            showError("Error planning route: " + e.getMessage());
        }
    }

    //Draws route on map
    public void drawRoute(Coordinates startingCoordinates, RouteResult result) {
        MediatorGUI mediator = getMediator();
        OverlayController overlay = mediator.getController();
        List<GeoPosition> track = new ArrayList<>();

        overlay.clearOverlayPainter();

        track.add(new GeoPosition(startingCoordinates.getLatitude(), startingCoordinates.getLongitude()));
        overlay.addWaypoint(String.valueOf(0), new MyWaypoint(startingCoordinates));
        Coordinates previousCoordinates = startingCoordinates;
        int count = 1;
        for (RouteStep step : result.getList()) {
            Coordinates nextCoord = step.getTo();
            overlay.addWaypoint(String.valueOf(count), new MyWaypoint(nextCoord));

            if (step.getMode().equals("ride")) {
                // add track marshrut
                addRideTrack(track, previousCoordinates, (RouteStepRide) step);
            }
            track.add(new GeoPosition(nextCoord.getLatitude(), nextCoord.getLongitude()));
            previousCoordinates = nextCoord;
            count++;
        }

        RoutePainter routePainter = new RoutePainter(track);

        overlay.setAdditionalPainter(routePainter);
    }

    private void addRideTrack(List<GeoPosition> track, Coordinates start, RouteStepRide step) {
        DatabaseAdapterGUI database = getMediator().getDatabase();
        Coordinates finish = step.getTo();
        String trackId = step.getTripId();
        List<Coordinates> coordinates = database.getCoordinatesOnRoute(trackId, start, finish);
        for (Coordinates coord : coordinates) {
            track.add(new GeoPosition(coord.getLatitude(), coord.getLongitude()));
        }

    }

    @Override
    public void clearComponents() {
        super.clearComponents();
    }

    public void onOpen() {
        super.onOpen();
    };
}
