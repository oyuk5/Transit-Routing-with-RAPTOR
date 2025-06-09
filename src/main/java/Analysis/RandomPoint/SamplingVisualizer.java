package Analysis.RandomPoint;
import javax.swing.*;

import Analysis.AnalysisDatabaseAdapter;
import Models.Coordinates;
import Models.Stop;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SamplingVisualizer extends JPanel {

    private static final int PANEL_SIZE = 400;
    private static final int NUM_POINTS = 100000;

    private double minLat, minLon, maxLat, maxLon,centerLat, centerLon;
    private PointStrategy strategy;
    
    private final List<Point2D> points = new ArrayList<>();

    public SamplingVisualizer(Coordinates minPoint, Coordinates maxPoint, PointStrategy strat) {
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
        
        
        
        
        try {
            AnalysisDatabaseAdapter adapter = new AnalysisDatabaseAdapter();
            Coordinates minCoord = adapter.getMinimumCoordinates();
            Coordinates maxCoord = adapter.getMaximumCoordinates();
            List<Stop> stoplist = adapter.getStops();
            frame.add(new SamplingVisualizer(minCoord, maxCoord, new NormalRandomStrategy(minCoord, maxCoord, 0.15)));
            //frame.add(new SamplingVisualizer(adapter.getMinimumCoordinates(), adapter.getMaximumCoordinates(), new UniformStopStrategy(stoplist, 0.01)));
        } catch (Exception e) {
            // TODO: handle exception
        }
        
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