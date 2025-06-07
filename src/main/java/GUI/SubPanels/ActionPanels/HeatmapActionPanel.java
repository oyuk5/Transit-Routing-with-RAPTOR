package GUI.SubPanels.ActionPanels;

import javax.swing.JButton;
import javax.swing.JLabel;

import GUI.SubPanels.ChooseCoordinatePanel;
import GUI.Utilities.MediatorGUI;
import Models.Coordinates;

import javax.swing.Box;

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

        ChooseCoordinatePanel coordinatePanel = new ChooseCoordinatePanel(getMediator(), "startHeatmap");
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
        super.clearComponents();
    }

    public void onOpen(){
        super.onOpen();
    };

}
