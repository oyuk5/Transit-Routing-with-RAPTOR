package HeatMap;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import Models.Coordinates;

public class HeatmapPanel extends JPanel {
    private List<Coordinates> gridPoints;
    private Map<Coordinates, Integer> travelTimes;
    private int cellSize;

    public HeatmapPanel(List<Coordinates> gridPoints, Map<Coordinates, Integer> travelTimes, int cellSize) {
        this.gridPoints = gridPoints;
        this.travelTimes = travelTimes;
        this.cellSize = cellSize;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        for (Map.Entry<Coordinates, Integer> entry : travelTimes.entrySet()) {
            Coordinates coord = entry.getKey();
            int travelTime = entry.getValue();

            Rectangle cell = getCellForCoordinates(coord);
            if (cell != null) {
                Color color = getColorForTravelTime(travelTime);
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 128));
                g2d.fill(cell);
            }
        }
    }

    private Rectangle getCellForCoordinates(Coordinates coord) {
        for (Coordinates gridPoint : gridPoints) {
            if (gridPoint.equals(coord)) {
                int x = (int) (gridPoint.getLongitude() * cellSize);
                int y = (int) (gridPoint.getLatitude() * cellSize);
                return new Rectangle(x, y, cellSize, cellSize);
            }
        }
        return null;
    }

    private Color getColorForTravelTime(int travelTime) {
        if (travelTime <= 10) {
            return Color.GREEN;
        } else if (travelTime <= 20) {
            return Color.ORANGE;
        } else {
            return Color.RED;
        }
    }
}