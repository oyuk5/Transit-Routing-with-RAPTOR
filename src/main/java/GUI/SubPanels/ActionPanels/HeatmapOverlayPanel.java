package GUI.SubPanels.ActionPanels;

import Models.Coordinates;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class HeatmapOverlayPanel extends JPanel {
    private Map<Coordinates, Integer> heatmapData;

    public HeatmapOverlayPanel() {
        setOpaque(false);
    }

    public void setHeatmapData(Map<Coordinates, Integer> heatmapData) {
        this.heatmapData = heatmapData;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (heatmapData == null) return;

        Graphics2D g2d = (Graphics2D) g;
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f)); // transparency

        for (Map.Entry<Coordinates, Integer> entry : heatmapData.entrySet()) {
            Coordinates coord = entry.getKey();
            int travelTime = entry.getValue();


            Color color;
            if (travelTime <= 10) {
                color = new Color(0, 255, 0);
            } else if (travelTime <= 20) {
                color = new Color(255, 165, 0);
            } else {
                color = new Color(255, 0, 0);
            }

            // draws a heatmap square not working though
            int x = (int) coord.getLongitude();
            int y = (int) coord.getLatitude();
            g2d.setColor(color);
            g2d.fillRect(x, y, 10, 10); //graphics 2d not compatible with coordinates
        }
    }
}