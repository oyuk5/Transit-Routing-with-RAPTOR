package GUI.SubPanels.ActionPanels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.*;
import java.util.List;

import javax.swing.text.JTextComponent;

import RoutingAlgorithm.DataModels.FootpathTransfersGenerator;
import RoutingAlgorithm.DataModels.Records.StopData;
import RoutingAlgorithm.DataModels.Records.StopTime;
import RoutingAlgorithm.DataModels.TransitData;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

import GUI.Utilities.DatabaseAdapterGUI;
import GUI.Utilities.MediatorGUI;
import Models.Stop;

public class StopsActionPanel extends ActionPanel {
    static public List<Stop> chosenStops;
    List<String> stopNames;
    JComboBox<String> stopComboBox;
    private JPanel chosenStopsPanel;

    public StopsActionPanel(MediatorGUI mediator) {
        super(mediator);
    }

    @Override
    public String getName() {
        return "Activate/Deactivate Stops";
    }

    @Override
    public void initComponents() {
        stopNames = new ArrayList<>();

        add(Box.createVerticalStrut(20));

        DatabaseAdapterGUI databaseAdapter = getMediator().getDatabase();
        List<Stop> stops;
        try {
            stops = databaseAdapter.getStops();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error connecting to the database: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        stopComboBox = new JComboBox<>();
        stopComboBox.setEditable(true);
        LoadComboBox(stops, chosenStops);

        JTextComponent editor = (JTextComponent) stopComboBox.getEditor().getEditorComponent();

        editor.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String input = editor.getText();
                DefaultComboBoxModel<String> selectedModel = new DefaultComboBoxModel<>();
                for (String name : stopNames) {
                    if (name.toLowerCase().contains(input.toLowerCase())) {
                        selectedModel.addElement(name);
                    }
                }
                stopComboBox.setModel(selectedModel);
                editor.setText(input);
            }
        });
        stopComboBox.setSelectedItem(null); // Clear the selection
        stopComboBox.setMaximumRowCount(10); // Limit the number of visible items in the dropdown
        stopComboBox.setMinimumSize(new Dimension(200,30)); // Set the maximum size to the preferred size
        stopComboBox.setMaximumSize(new Dimension(200,30)); // Set the maximum size to the preferred size
        stopComboBox.setPrototypeDisplayValue("XXXXXXXXXXXXXXXXXXXXXX"); // Set the prototype display value to a string of the desired length
        stopComboBox.setAlignmentX(LEFT_ALIGNMENT);
        add(stopComboBox);
        add(Box.createVerticalStrut(20));

        // Button to simulate search
        JButton toggleButton = new JButton("Toggle");
        toggleButton.addActionListener(e -> {
            String input = ((String) stopComboBox.getEditor().getItem()).trim();
            for (Stop stop : stops) {
                if (stop.getName().toLowerCase().equals(input.toLowerCase())) {
                    chosenStops.add(stop);
                }
            }

            if (!chosenStops.isEmpty()) {
                for (Stop stop : chosenStops) {
                    LoadComboBox(stops, chosenStops);
                    refreshChosenStopsPanel(stops);
                    TransitData.stoplist.remove(stop);
                    StopData stopData = new StopData(stop.getStopId(), stop.getCoordinates().getLatitude(), stop.getCoordinates().getLongitude());
                    TransitData.stopsData.remove(stopData);
                    TransitData.allStopIds.remove(stop.getStopId());
                    TransitData.loadRoutesServingStops();
                    FootpathTransfersGenerator footpathTransfersGenerator = new FootpathTransfersGenerator();
                    TransitData.footpathGraph = footpathTransfersGenerator.generateFootpathTransfers(TransitData.stopsData);
                    Map<String, List<StopTime>> stopTimesByTripIdMap = TransitData.loadStopTimesGroupedByTrip();
                    Map<String, String> tripIdToRouteIdMap = TransitData.loadTripToRouteMapping();
                    TransitData.loadTripsByIdsAndRouteToTrips(stopTimesByTripIdMap, tripIdToRouteIdMap);
                    System.out.println("Toggle stop: " + stop);
                }
            } else {
                System.out.println("Not found: " + input);
            }
        });
        add(toggleButton);
        add(Box.createVerticalStrut(20));
        chosenStopsPanel = new JPanel();
        chosenStopsPanel.setLayout(new BoxLayout(chosenStopsPanel, BoxLayout.Y_AXIS));
        chosenStopsPanel.setAlignmentX(LEFT_ALIGNMENT);


        chosenStopsPanel = new JPanel();
        chosenStopsPanel.setLayout(new javax.swing.BoxLayout(chosenStopsPanel, javax.swing.BoxLayout.Y_AXIS));
        chosenStopsPanel.setAlignmentX(LEFT_ALIGNMENT);
        JScrollPane scrollPane = new JScrollPane(chosenStopsPanel);
        scrollPane.setAlignmentX(LEFT_ALIGNMENT);
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        scrollPane.setPreferredSize(new Dimension(300, 0));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scrollPane);

    }

    private void LoadComboBox(List<Stop> stops, List<Stop> chosenStops) {
        stopNames.clear();
        Set<String> seen = new HashSet<>();
        for (Stop stop : stops) {
            if (!chosenStops.contains(stop) && seen.add(stop.getName())) {
                stopNames.add(stop.getName());
            }
        }

        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (String name : stopNames) {
            model.addElement(name);
        }
        stopComboBox.setModel(model);
    }

    private void refreshChosenStopsPanel(List<Stop> stops) {
        chosenStopsPanel.removeAll();
        List<String> closedStopNames = new ArrayList<>();
        for (Stop stop : chosenStops) {
            if (!closedStopNames.contains(stop.getName().toLowerCase())) {
                closedStopNames.add(stop.getName().toLowerCase());
            }
        }

        for(String closedStopName : closedStopNames) {
            JPanel tile = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;



            JLabel nameLabel = new JLabel("<html><div style='width:155px;'>Stop closed: " + closedStopName + "</div></html>");
            tile.add(nameLabel, gbc);

            JButton openButton = new JButton("Open stop");
            gbc.gridx = 1;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            gbc.anchor = GridBagConstraints.CENTER;

            tile.add(openButton, gbc);


            openButton.setFocusable(false);
            openButton.setMargin(new java.awt.Insets(2, 6, 2, 6));
            openButton.addActionListener(e -> {
                chosenStops.removeIf(stop -> stop.getName().toLowerCase().equals(closedStopName.toLowerCase()));
                LoadComboBox(stops, chosenStops);
                refreshChosenStopsPanel(stops);
                for (Stop stop : stops) {
                    if (stop.getName().equalsIgnoreCase(closedStopName)) {
                        TransitData.stoplist.add(stop);
                        StopData stopData = new StopData(stop.getStopId(), stop.getCoordinates().getLatitude(), stop.getCoordinates().getLongitude());
                        TransitData.stopsData.add(stopData);
                        TransitData.allStopIds.add(stop.getStopId());

                        TransitData.loadRoutesServingStops();
                        FootpathTransfersGenerator footpathTransfersGenerator = new FootpathTransfersGenerator();
                        TransitData.footpathGraph = footpathTransfersGenerator.generateFootpathTransfers(TransitData.stopsData);

                        Map<String, List<StopTime>> stopTimesByTripIdMap = TransitData.loadStopTimesGroupedByTrip();
                        Map<String, String> tripIdToRouteIdMap = TransitData.loadTripToRouteMapping();
                        TransitData.loadTripsByIdsAndRouteToTrips(stopTimesByTripIdMap, tripIdToRouteIdMap);

                        System.out.println("Reopened stop: " + stop);
                        break;
                    }
                }
            });

            tile.add(nameLabel);
            tile.add(Box.createHorizontalStrut(10));
            tile.add(openButton);
            tile.setAlignmentX(LEFT_ALIGNMENT);
            tile.setMaximumSize(new Dimension(300, 30));
            chosenStopsPanel.add(tile);
        }
        chosenStopsPanel.revalidate();
        chosenStopsPanel.repaint();
    }




    @Override
    public void clearComponents() {
        
    }

    private void drawWaypoints(MediatorGUI mediator){
        JXMapViewer mapViewer = mediator.getMapViewer();
        List<Stop> allStops = null;
        try {
            allStops = mediator.getDatabase().getStops();
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<GeoPosition> geoPositionsList = new ArrayList<>();
        for (Stop stop : allStops) {
            geoPositionsList.add(new GeoPosition(stop.getCoordinates().getLatitude(), stop.getCoordinates().getLongitude()));
        }
        Set<Waypoint> waypoints = new HashSet<Waypoint>();
        for (GeoPosition geoPosition : geoPositionsList) {
            waypoints.add(new DefaultWaypoint(geoPosition));
        }
        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<Waypoint>();
        waypointPainter.setWaypoints(waypoints);

        // Create a compound painter that uses both the route-painter and the waypoint-painter
        List<Painter<JXMapViewer>> painters = new ArrayList<Painter<JXMapViewer>>();
        painters.add(waypointPainter);

        CompoundPainter<JXMapViewer> painter = new CompoundPainter<JXMapViewer>(painters);
        mapViewer.setOverlayPainter(painter);
        
    }

}
