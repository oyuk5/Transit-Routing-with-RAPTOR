package GUI.SubPanels.ActionPanels;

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

import GUI.SubPanels.ChooseCoordinatePanel;
import GUI.Utilities.MediatorGUI;
import models.Coordinates;

import javax.smartcardio.Card;
import javax.swing.Box;
import javax.swing.BoxLayout;

public class HeatmapActionPanel extends ActionPanel {

    public HeatmapActionPanel(MediatorGUI mediator) {
        super(mediator);
    }

    @Override
    public String getName() {
        return "Heatmap";
    }

    @Override
    public void initComponents() {
        add(Box.createVerticalStrut(20));

        JLabel startLabel = new JLabel("Source point coordinates:");
        startLabel.setAlignmentX(LEFT_ALIGNMENT);
        add(startLabel);

        ChooseCoordinatePanel coordinatePanel = new ChooseCoordinatePanel(getMediator());
        add(coordinatePanel);

        add(Box.createVerticalStrut(30));

        JButton drawHeatmapButton = new JButton("Draw heatmap");
        drawHeatmapButton.setAlignmentX(LEFT_ALIGNMENT);
        drawHeatmapButton.addActionListener(e -> {
            // Implement the action to plan the route here
            Coordinates coordinates = coordinatePanel.getCoordinates();
            if(coordinates == null) {
                System.out.println("Please select valid coordinates.");
            } else {
                System.out.println("Drawing heatmap from " + coordinates);
            }
        });
        add(drawHeatmapButton);
    }

    @Override
    public void clearComponents() {
        
    }

}
