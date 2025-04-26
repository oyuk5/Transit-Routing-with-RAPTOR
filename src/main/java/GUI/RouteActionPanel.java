package GUI;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.sql.SQLException;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import models.Coordinates;
import DB.ZipToDatabase;

import javax.smartcardio.Card;
import javax.swing.Box;
import javax.swing.BoxLayout;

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

        routePanel.add(Box.createVerticalStrut(20));

        JButton planRouteButton = new JButton("Plan Route");
        planRouteButton.setAlignmentX(LEFT_ALIGNMENT);
        planRouteButton.addActionListener(e -> {
            Coordinates startCoordinates = startCoordinatePanel.getCoordinates();
            Coordinates endCoordinates = endCoordinatePanel.getCoordinates();
            if(startCoordinates == null || endCoordinates == null) {
                showError("Please select valid coordinates.");
            } else {
                planRoute(startCoordinates, endCoordinates);
            }
        });
        routePanel.add(planRouteButton);
        
        add(routePanel);
    }

    private void importGTFSData() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select GTFS Data File");
        fileChooser.setFileFilter(new FileNameExtensionFilter("ZIP files", "zip"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            statusLabel.setText("Importing GTFS data...");
            
            // Run the import in a background thread to keep UI responsive
            new Thread(() -> {
                try {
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
                }
            }).start();
        }
    }

    private void planRoute(Coordinates start, Coordinates end) {
        System.out.println("Planning route from " + start + " to " + end);
        // Implement route planning logic here
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this,
            message,
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void clearComponents() {
        statusLabel.setText("No GTFS data loaded");
    }
}
