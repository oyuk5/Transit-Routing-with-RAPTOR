package GUI.SubPanels.ActionPanels;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.*;
import java.util.List;

import javax.swing.text.JTextComponent;

import RoutingAlgorithm.RaptorBuild;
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

import Analysis.Model;
import Analysis.RandomPoint.NormalRandomStrategy;
import Analysis.RandomPoint.PointStrategy;
import Analysis.RandomPoint.UniformRandomStrategy;
import Analysis.RandomPoint.UniformStopStrategy;
import GUI.Utilities.DatabaseAdapterGUI;
import GUI.Utilities.MediatorGUI;
import GUI.Utilities.Modelliing.ModelThread;
import GUI.Utilities.Waypoint.MyWaypoint;
import GUI.Utilities.Waypoint.OverlayController;
import Models.Coordinates;
import Models.Stop;

public class StopsActionPanel extends ActionPanel {
    static public List<Stop> chosenStops;
    List<String> stopNames;
    JComboBox<String> stopComboBox;
    private JPanel chosenStopsPanel;
    private RaptorBuild finder;
    private List<Stop> stops;
    private Map<String, MyWaypoint> waypoints = null;
    private List<Painter<JXMapViewer>> points = null;

    public StopsActionPanel(MediatorGUI mediator) {
        super(mediator);
        finder = getMediator().getRaptorBuild();
    }

    @Override
    public String getName() {
        return "Activate/Deactivate Stops";
    }

    //GUI  for closing bus stops button
    @Override
    public void initComponents() {
        stopNames = new ArrayList<>();

        add(Box.createVerticalStrut(20));

        DatabaseAdapterGUI databaseAdapter = getMediator().getDatabase();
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
        JButton toggleButton = new JButton("Remove");
        toggleButton.addActionListener(e -> {
            String input = ((String) stopComboBox.getEditor().getItem()).trim();
            for (Stop stop : stops) {
                if (input.toLowerCase().equals(stopNameAndID(stop).toLowerCase())) {
                    chosenStops.add(stop);
                }
            }

            for (Stop stop : chosenStops) {
               getMediator().getController().addWaypoint(stop.getStopId(), new MyWaypoint(stop.getCoordinates(), Color.BLACK));
            }

            if (!chosenStops.isEmpty()) {
                LoadComboBox(stops, chosenStops);
                refreshChosenStopsPanel(stops);


                finder.closeStops(new HashSet<>(chosenStops), false);
                System.out.println("Stops closed: " + input);
            } else {
                System.out.println("Not found: " + input);
            }
            editor.setText("");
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
        scrollPane.setMaximumSize(new Dimension(200, 300));
        scrollPane.setPreferredSize(new Dimension(200, 300));
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setAlignmentX(LEFT_ALIGNMENT);
        add(scrollPane);

        String[] strategyNames = {"Uniform Map", "Normal Map", "Uniform Stop"};
        JComboBox<String> strategyBox = new JComboBox<>(strategyNames);
        strategyBox.setMaximumSize(new Dimension(200,20));
        strategyBox.setAlignmentX(LEFT_ALIGNMENT);
        add(strategyBox);

        
        ModelThread[] modelThread = new ModelThread[1];
        modelThread[0] = null;
        add(Box.createVerticalStrut(20));

        JButton modelButton = new JButton("Model");
        modelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if(modelThread[0]!=null && modelThread[0].isAlive()){
                    return;
                }
                PointStrategy strat;
                Coordinates minCoord, maxCoord;
                try{
                    minCoord = databaseAdapter.getMinimumCoordinates();
                    maxCoord = databaseAdapter.getMaximumCoordinates();
                } catch(Exception er){
                    System.err.println("Min/maxpoint not found");
                    return;
                }
                
                if("Uniform Map".equals(strategyBox.getSelectedItem())){
                    strat = new UniformRandomStrategy(minCoord, maxCoord);
                } else if("Normal Map".equals(strategyBox.getSelectedItem())){
                    strat = new NormalRandomStrategy(minCoord, maxCoord);
                } else if("Uniform Stop".equals(strategyBox.getSelectedItem())){
                    strat = new UniformStopStrategy(stops);
                } else {
                    System.err.println("Strategy not specified");
                    return;
                }
                modelThread[0] = new ModelThread(getMediator(), stops, chosenStops, strat);
                modelThread[0].start();
            }
        });
        modelButton.setMinimumSize(new Dimension(100,20));
        modelButton.setMaximumSize(new Dimension(100,20));
        add(modelButton);
        add(Box.createVerticalStrut(5));

        JButton stopButton = new JButton("Stop");
        stopButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if(modelThread[0]!=null && modelThread[0].isAlive()){
                    modelThread[0].stopRunning();
                    try {
                        modelThread[0].join();
                    } catch (Exception er) {
                        System.err.println("Error");
                    }
                    modelThread[0].printCount();

                }
            }
        });
        stopButton.setMinimumSize(new Dimension(100,20));
        stopButton.setMaximumSize(new Dimension(100,20));
        add(stopButton);
        add(Box.createVerticalStrut(5));
        
        OverlayController overlay = getMediator().getController();
        JButton wayButton = new JButton("Waypoints");
        wayButton.addActionListener(new ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if(waypoints == null){
                    waypoints = new HashMap<String, MyWaypoint>(overlay.getWaypoints());
                    overlay.clearWaypoints();
                } else {
                    overlay.setWaypoints(waypoints);
                    waypoints = null;
                }
                overlay.updateOverlayPainter();
            }
        });
        wayButton.setMinimumSize(new Dimension(100,20));
        wayButton.setMaximumSize(new Dimension(100,20));
        add(wayButton);
        add(Box.createVerticalStrut(5));

        JButton randomButton = new JButton("Points");
        randomButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if(points == null){
                    points = overlay.getAdditionalPainter();
                    overlay.clearAdditionalPainters();
                } else {
                    for(Painter<JXMapViewer> p : points){
                        overlay.addAdditionalPainterwithoutUpdate(p);
                    }  
                    points = null;
                }
                overlay.updateOverlayPainter();
            }
        });
        randomButton.setMinimumSize(new Dimension(100,20));
        randomButton.setMaximumSize(new Dimension(100,20));
        add(randomButton);
        add(Box.createVerticalStrut(5));
        
    }

    private void LoadComboBox(List<Stop> stops, List<Stop> chosenStops) {
        stopNames.clear();
        for (Stop stop : stops) {
            if (!chosenStops.contains(stop)) {
                stopNames.add(stopNameAndID(stop));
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

        for(Stop stop : chosenStops) {
            String closedStopId = stop.getStopId();
            JPanel tile = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;



            JLabel nameLabel = new JLabel("<html><div style='width:105px;'>Stop closed: " + stopNameAndID(stop) + "</div></html>");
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
                
                getMediator().getController().addWaypoint(stop.getStopId(), new MyWaypoint(stop.getCoordinates(), Color.WHITE));
                chosenStops.remove(stop);
                LoadComboBox(stops, chosenStops);
                refreshChosenStopsPanel(stops);
                finder.openStops(new HashSet<>(chosenStops), closedStopId, false);
                System.out.println("Reopened stops: " + closedStopId);
            });

            tile.add(nameLabel);
            tile.add(Box.createHorizontalStrut(10));
            tile.add(openButton);
            tile.setAlignmentX(LEFT_ALIGNMENT);
            tile.setMaximumSize(new Dimension(180, 30));
            chosenStopsPanel.add(tile);
        }
        chosenStopsPanel.revalidate();
        chosenStopsPanel.repaint();
    }

    private String stopNameAndID(Stop stop){
        return stop.getName()+"("+stop.getStopId()+")";
    }


    @Override
    public void clearComponents() {
        super.clearComponents();
    }

    public void onOpen(){
        super.onOpen();
        for (Stop stop : stops) {
            if(chosenStops.contains(stop)){
                getMediator().getController().addWaypointWIthoutUpdate(stop.getStopId(), new MyWaypoint(stop.getCoordinates(), Color.BLACK));
            } else {
                getMediator().getController().addWaypointWIthoutUpdate(stop.getStopId(), new MyWaypoint(stop.getCoordinates(), Color.WHITE));
            }
        }
        getMediator().getController().updateOverlayPainter();
    };
}
