package GUI.SubPanels.ActionPanels;

import javax.swing.BoxLayout;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.MouseInputListener;
import javax.swing.text.JTextComponent;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

import GUI.Utilities.DatabaseAdapterGUI;
import GUI.Utilities.MediatorGUI;
import models.Stop;

import javax.smartcardio.Card;
import javax.swing.Box;
import javax.swing.BoxLayout;

public class StopsActionPanel extends ActionPanel {

    public StopsActionPanel(MediatorGUI mediator) {
        super(mediator);
    }

    @Override
    public String getName() {
        return "Activate/Deactivate Stops";
    }

    @Override
    public void initComponents() {

        add(Box.createVerticalStrut(20));

        DatabaseAdapterGUI databaseAdapter = getMediator().getDatabase();
        //List<Stop> stops;
        List<Stop> stops = new ArrayList<>();
        try {
            //stops = databaseAdapter.getStops();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error connecting to the database: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        List<String> stopNames = new ArrayList<>();
        for (Stop stop : stops) {
            if (!stopNames.contains(stop.getName())) {
                stopNames.add(stop.getName());
            }
            
        }
        JComboBox<String> stopComboBox = new JComboBox<>(stopNames.toArray(new String[0]));
        stopComboBox.setEditable(true);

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
            

            List<Stop> chosenStops = new ArrayList<>();
            String input = ((String) stopComboBox.getEditor().getItem()).trim();
            for (Stop stop : stops) {
                if (stop.getName().toLowerCase().equals(input.toLowerCase())) {
                    chosenStops.add(stop);
                }
            }

            if (!chosenStops.isEmpty()) {
                for (Stop stop : chosenStops) {
                    System.out.println("Toggle stop: " + stop);
                }
            } else {
                System.out.println("Not found: " + input);
            }
        });

        
        add(toggleButton);
        add(Box.createVerticalStrut(20));

        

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
