package GUI;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;

import models.Coordinates;

import javax.smartcardio.Card;
import javax.swing.Box;
import javax.swing.BoxLayout;

public class RouteActionPanel extends ActionPanel {

    public RouteActionPanel(MediatorGUI mediator) {
        super(mediator);
    }

    @Override
    public String getName() {
        return "Plan Route";
    }

    @Override
    public void initComponents() {
        // Initialize components here
        
        add(Box.createVerticalStrut(20));

        JLabel startLabel = new JLabel("Start Coordinate:");
        startLabel.setAlignmentX(LEFT_ALIGNMENT);
        add(startLabel);

        ChooseCoordinatePanel startCoordinatePanel = new ChooseCoordinatePanel(getMediator());
        add(startCoordinatePanel);


        add(Box.createVerticalStrut(30));

        JLabel endLabel = new JLabel("End Coordinate:");
        startLabel.setAlignmentX(LEFT_ALIGNMENT);
        add(endLabel);

        ChooseCoordinatePanel endCoordinatePanel = new ChooseCoordinatePanel(getMediator());
        add(endCoordinatePanel);

        add(Box.createVerticalStrut(30));

        JButton planRouteButton = new JButton("Plan Route");
        planRouteButton.setAlignmentX(LEFT_ALIGNMENT);
        planRouteButton.addActionListener(e -> {
            // Implement the action to plan the route here
            Coordinates startCoordinates = startCoordinatePanel.getCoordinates();
            Coordinates endCoordinates = endCoordinatePanel.getCoordinates();
            if(startCoordinates == null || endCoordinates == null) {
                System.out.println("Please select valid coordinates.");
            } else {
                System.out.println("Planning route from " + startCoordinates + " to " + endCoordinates);
                // plan route
            }
        });
        add(planRouteButton);
    }

    @Override
    public void clearComponents() {
        
    }

}
