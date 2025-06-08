package GUI.SubPanels.ActionPanels;

import javax.swing.JButton;
import javax.swing.JLabel;

import GUI.SubPanels.ChooseCoordinatePanel;
import GUI.Utilities.MediatorGUI;
import HeatMap.HeatMap;
import Models.Coordinates;
import RoutingAlgorithm.DataModels.TransitData;
import org.jxmapviewer.JXMapViewer;

import javax.swing.Box;
import java.util.Map;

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
            Coordinates coordinates = coordinatePanel.getCoordinates();
            if (coordinates == null) {
                System.out.println("Please select valid coordinates.");
            } else {
                System.out.println("Drawing heatmap from " + coordinates);

                TransitData transitData = TransitData.getInstance();
                HeatMap heatMap = new HeatMap(transitData);
                Map<Coordinates, Integer> heatmapData = heatMap.generateHeatMap(coordinates, "20240506 08:00");

                HeatmapOverlayPanel overlayPanel = new HeatmapOverlayPanel();
                overlayPanel.setHeatmapData(heatmapData);

                JXMapViewer mapViewer = getMediator().getMapViewer();
                mapViewer.add(overlayPanel);
                mapViewer.repaint();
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
