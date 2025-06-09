package GUI.SubPanels.ActionPanels;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;

import GUI.SubPanels.ChooseCoordinatePanel;
import GUI.SubPanels.DatePicker;
import GUI.SubPanels.TimePicker;
import GUI.Utilities.MediatorGUI;
import HeatMap.HeatMapCreator;
import Models.Coordinates;
import RoutingAlgorithm.DataModels.TransitData;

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

        JPanel dateTimePickerPanel = new JPanel();
        dateTimePickerPanel.setLayout(new BoxLayout(dateTimePickerPanel, BoxLayout.Y_AXIS));
        dateTimePickerPanel.setBorder(BorderFactory.createTitledBorder("Pick date and time"));

        DatePicker datePicker = new DatePicker();
        dateTimePickerPanel.add(datePicker);

        TimePicker timePicker = new TimePicker();
        dateTimePickerPanel.add(timePicker);

        add(dateTimePickerPanel);

        JButton drawHeatmapButton = new JButton("Draw heatmap");
        drawHeatmapButton.setAlignmentX(LEFT_ALIGNMENT);
        add(drawHeatmapButton);
        drawHeatmapButton.addActionListener(e -> {
            Coordinates coordinates = coordinatePanel.getCoordinates();
            if (coordinates == null) {
                System.out.println("Please select valid coordinates.");
            } else {
                System.out.println("Drawing heatmap from " + coordinates);

                Date selectedDate = datePicker.getSelectedDate();
                if (selectedDate == null) {
                    System.out.println("Please select a departure date.");
                    return;
                }
                String dateString = new SimpleDateFormat("yyyyMMdd").format(selectedDate);

                Date selectedTime = timePicker.getSelectedTime();
                String timeString = new SimpleDateFormat("HH:mm").format(selectedTime);

                String departureDateTime = dateString + " " + timeString;
                try {
                    HeatMapCreator heatMap = new HeatMapCreator(TransitData.getInstance());
                    Map<Coordinates, Integer> heatMapData = heatMap.generateHeatMap(coordinates, departureDateTime);

                    JXMapViewer mapViewer = getMediator().getMapViewer();
                    Painter<JXMapViewer> stopHeatmapPainter = new Painter<JXMapViewer>() {
                        @Override
                        public void paint(Graphics2D g, JXMapViewer map, int width, int height) {
                            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                            final int minMinutes = heatMapData.values().stream().filter(v -> v >= 0)
                                    .mapToInt(Integer::intValue).min().orElse(0);
                            final int maxMinutes = heatMapData.values().stream().filter(v -> v >= 0)
                                    .mapToInt(Integer::intValue).max().orElse(60);

                            BufferedImage heatmapImg = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                            Graphics2D gHeatmap = heatmapImg.createGraphics();

                            gHeatmap.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                            gHeatmap.setRenderingHint(RenderingHints.KEY_RENDERING,
                                    RenderingHints.VALUE_RENDER_QUALITY);
                            gHeatmap.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                            gHeatmap.setComposite(java.awt.AlphaComposite.getInstance(
                                    java.awt.AlphaComposite.SRC_OVER, 0.8f));

                            int zoom = map.getZoom();
                            int radius = calculateRadius(zoom);

                            System.out.println("Current zoom: " + zoom + ", Calculated radius: " + radius);

                            int pointsDrawn = 0;
                            for (Map.Entry<Coordinates, Integer> entry : heatMapData.entrySet()) {
                                Coordinates stopCoords = entry.getKey();
                                int arrivalTime = entry.getValue();

                                Color baseColor = getAdvancedHeatmapColor(arrivalTime, minMinutes, maxMinutes);

                                GeoPosition stopPos = new GeoPosition(stopCoords.getLatitude(),
                                        stopCoords.getLongitude());
                                Point2D worldPos = map.getTileFactory().geoToPixel(stopPos, map.getZoom());
                                Point viewportTopLeft = map.getViewportBounds().getLocation();

                                int x = (int) (worldPos.getX() - viewportTopLeft.x);
                                int y = (int) (worldPos.getY() - viewportTopLeft.y);

                                int alphaCenter = getAlphaForZoom(zoom);
                                java.awt.RadialGradientPaint gradient = new java.awt.RadialGradientPaint(
                                        x, y, radius,
                                        new float[] { 0.0f, 0.4f, 0.7f, 1.0f },
                                        new Color[] {
                                                new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(),
                                                        alphaCenter),
                                                new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(),
                                                        alphaCenter * 3 / 4),
                                                new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(),
                                                        alphaCenter / 3),
                                                new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(),
                                                        0)
                                        });

                                gHeatmap.setPaint(gradient);
                                gHeatmap.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
                                pointsDrawn++;
                            }

                            System.out.println("Points drawn: " + pointsDrawn + " out of " + heatMapData.size());

                            gHeatmap.dispose();

                            BufferedImage blurredImg = applyGaussianBlur(heatmapImg, 1);

                            g.drawImage(blurredImg, 0, 0, null);

                            drawColorLegend(g, width, height, minMinutes, maxMinutes);

                            g.setColor(Color.BLACK);
                            g.drawString("Zoom: " + zoom + " | Points: " + pointsDrawn, 10, 20);
                        }
                    };

                    mapViewer.setOverlayPainter(stopHeatmapPainter);

                    mapViewer.removePropertyChangeListener("zoom", null);
                    mapViewer.addPropertyChangeListener("zoom", evt -> {
                        System.out.println("Zoom changed from " + evt.getOldValue() + " to " + evt.getNewValue());
                        mapViewer.repaint();
                    });

                    mapViewer.repaint();

                    System.out.println("Heatmap displayed with " + heatMapData.size() + " points");
                } catch (Exception ex) {
                    ex.printStackTrace();
                    System.err.println("Error running HeatMap: " + ex.getMessage());
                }
            }
        });
    }

    private int calculateRadius(int zoom) {
        if (zoom <= 3)
            return 400;
        else if (zoom <= 4)
            return 200;
        else if (zoom <= 5)
            return 100;
        else if (zoom <= 6)
            return 60;
        else
            return 30;
    }

    private int getAlphaForZoom(int zoom) {

        if (zoom <= 3)
            return 120;
        else if (zoom <= 4)
            return 150;
        else if (zoom <= 5)
            return 180;
        else
            return 200;
    }

    private Color getAdvancedHeatmapColor(int minutes, int min, int max) {
        float hue;
        float saturation = 0.85f;
        float brightness = 0.95f;

        if (minutes <= 30) {
            float greenRatio = Math.min(1.0f, (float) minutes / 30.0f);
            hue = 120f - (greenRatio * 20f);
            saturation = 0.7f + (greenRatio * 0.15f);
        } else if (minutes <= 60) {

            float yellowRatio = (float) (minutes - 30) / 30.0f;
            hue = 100f - (yellowRatio * 40f);
            saturation = 0.85f;
            brightness = 0.95f;
        } else {
            float redRatio = Math.min(1.0f, (float) (minutes - 60) / Math.max(1, max - 60));
            hue = 60f - (redRatio * 60f);
            saturation = 0.85f + (redRatio * 0.1f);
            brightness = 0.95f - (redRatio * 0.1f);
        }

        return Color.getHSBColor(hue / 360f, saturation, brightness);
    }

    private BufferedImage applyGaussianBlur(BufferedImage source, int radius) {
        if (radius <= 0)
            return source;

        BufferedImage blurred = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = blurred.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int smallWidth = source.getWidth() / (radius + 1);
        int smallHeight = source.getHeight() / (radius + 1);

        if (smallWidth > 0 && smallHeight > 0) {
            BufferedImage small = new BufferedImage(smallWidth, smallHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gSmall = small.createGraphics();
            gSmall.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            gSmall.drawImage(source, 0, 0, smallWidth, smallHeight, null);
            gSmall.dispose();

            g2d.drawImage(small, 0, 0, source.getWidth(), source.getHeight(), null);
        } else {
            g2d.drawImage(source, 0, 0, null);
        }

        g2d.dispose();

        return blurred;
    }

    private void drawColorLegend(Graphics2D g, int width, int height, int minMinutes, int maxMinutes) {
        int legendWidth = 200;
        int legendHeight = 15;
        int legendX = width - legendWidth - 20;
        int legendY = height - 50;

        int zoneWidth = legendWidth / 3;
        int zone3Width = legendWidth - 2 * zoneWidth;

        g.setColor(new Color(0, 200, 0));
        g.fillRect(legendX, legendY, zoneWidth, legendHeight);

        g.setColor(new Color(200, 200, 0));
        g.fillRect(legendX + zoneWidth, legendY, legendWidth / 3, legendHeight);

        g.setColor(new Color(200, 0, 0));
        g.fillRect(legendX + zone3Width + zoneWidth, legendY, legendWidth / 3, legendHeight);

        g.setColor(Color.BLACK);
        g.drawRect(legendX, legendY, legendWidth, legendHeight);
        g.drawLine(legendX + legendWidth / 3, legendY, legendX + legendWidth / 3, legendY + legendHeight);
        g.drawLine(legendX + 2 * legendWidth / 3, legendY, legendX + 2 * legendWidth / 3, legendY + legendHeight);

        g.setColor(Color.BLACK);
        g.drawString("< 30 min", legendX + 5, legendY - 3);
        g.drawString("30-60 min", legendX + legendWidth / 3 + 5, legendY - 3);
        g.drawString("> 60 min", legendX + 2 * legendWidth / 3 + 5, legendY - 3);

        g.drawString("Travel Time Zones", legendX + legendWidth / 2 - 40, legendY + legendHeight + 15);
    }

    @Override
    public void clearComponents() {
        super.clearComponents();
    }

    public void onOpen() {
        super.onOpen();
    }
}