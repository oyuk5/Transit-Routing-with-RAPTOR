package Analysis;
import javax.swing.*;

import Models.Coordinates;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SamplingVisualizer extends JPanel {

    private static final int PANEL_SIZE = 400;
    private static final int NUM_POINTS = 100000;
    private static final double SQUARE_SIZE = 2.0;
    private static final double STD_DEV = 0.3;

    private double minLat, minLon, maxLat, maxLon,centerLat, centerLon;
    private RandomPointStrategy strategy;
    
    private final List<Point2D> points = new ArrayList<>();

    public SamplingVisualizer(Coordinates minPoint, Coordinates maxPoint, RandomPointStrategy strat) {
        // Generate the points

        this.minLat = minPoint.getLatitude();
        this.minLon = minPoint.getLongitude();
        this.maxLat = maxPoint.getLatitude();
        this.maxLon = maxPoint.getLongitude();
        this.centerLat = (minLat + maxLat)/2;
        this.centerLon = (minLon + maxLon)/2;
        this.strategy = strat;
        for (int i = 0; i < NUM_POINTS; i++) {
            points.add(samplePoint());
        }
        setPreferredSize(new Dimension(PANEL_SIZE, PANEL_SIZE));
        setBackground(Color.WHITE);
    }

    private Point2D samplePoint() {
        Coordinates coord = strategy.randomPoint();
        return new Point2D(coord.getLatitude(), coord.getLongitude());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Draw each point
        g2d.setColor(new Color(50, 50, 200, 100));  // semi-transparent blue
        for (Point2D point : points) {
            int px = (int) ((point.x - minLat) * PANEL_SIZE / (maxLat - minLat));
            int py = (int) ((-point.y + maxLon) * PANEL_SIZE / (maxLon - minLon)); // y is flipped
            g2d.fillRect(px, py, 1, 1);
        }

        // Draw border
        g2d.setColor(Color.BLACK);
        g2d.drawRect(0, 0, PANEL_SIZE - 1, PANEL_SIZE - 1);
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Center-Biased Sampling");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Coordinates minCoord = new Coordinates(1, 3);
        Coordinates maxCoord = new Coordinates(5, 15);
        frame.add(new SamplingVisualizer(minCoord, maxCoord, new NormalRandomStrategy(minCoord, maxCoord)));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    // Simple point class
    private static class Point2D {
        double x, y;
        Point2D(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
}