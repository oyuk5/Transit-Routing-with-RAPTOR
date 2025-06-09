package GUI.SubPanels.ActionPanels;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;

import GUI.SubPanels.ChooseCoordinatePanel;
import GUI.Utilities.MediatorGUI;
import Models.Coordinates;
import Models.Stop;
import RoutingAlgorithm.DataModels.TransitData;
import RoutingAlgorithm.Raptor.RaptorAlgorithm;
import RoutingAlgorithm.Utils.CalendarUtil;
import RoutingAlgorithm.Utils.FindStop;
import RoutingAlgorithm.Utils.Time.TimeUtils;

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
                RaptorAlgorithm raptorAlgorithm = new RaptorAlgorithm();
                FindStop findStop = new FindStop();
                TimeUtils timeUtils = new TimeUtils();
                CalendarUtil calendarUtil = new CalendarUtil();
                
                String departureTime = calendarUtil.parseTime("20240506 08:00");
                LocalDate departureDate = calendarUtil.parseDate("20240506 08:00");
                List<Stop> startStops = transitData.stoplist;
                HashMap<Stop, Integer> startStopTimes = new HashMap<>();
                for (Stop stop : startStops) {
                    int departureTimeSec = (int) (timeUtils.timeToSeconds(departureTime)
                        + findStop.CalculateWalkToStop(stop, coordinates.getLatitude(), coordinates.getLongitude()));
                    startStopTimes.put(stop, departureTimeSec);
                }
                raptorAlgorithm.run(startStopTimes, departureDate);
                System.out.println("RAPTOR completed - extracting stop arrival times...");

                Map<Stop, Integer> stopArrivalTimes = new HashMap<>();
                int startTime = timeUtils.timeToSeconds(departureTime);

                for (Stop stop : transitData.stoplist) {
                    int arrivalTime = startTime + (int)findStop.CalculateWalkToStop(stop, coordinates.getLatitude(), coordinates.getLongitude());
                    stopArrivalTimes.put(stop, arrivalTime);
                }

                final int minTime = stopArrivalTimes.values().stream().mapToInt(Integer::intValue).min().orElse(0);
                final int maxTime = stopArrivalTimes.values().stream().mapToInt(Integer::intValue).max().orElse(1);
                final int timeRange = (maxTime - minTime == 0) ? 1 : (maxTime - minTime); // avoid division by zero

                JXMapViewer mapViewer = getMediator().getMapViewer();

                Painter<JXMapViewer> stopHeatmapPainter = new Painter<JXMapViewer>() {
                    @Override
                    public void paint(Graphics2D g, JXMapViewer map, int width, int height) {
                        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, 
                                         java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                        
                        int zoomLevel = map.getZoom();
                        double zoomFactor = 0.25; 
                        
                        for (Map.Entry<Stop, Integer> entry : stopArrivalTimes.entrySet()) {
                            Stop stop = entry.getKey();
                            int arrivalTime = entry.getValue();
                            
                            double normalizedTime = (double)(arrivalTime - minTime) / timeRange;
                            
                            Coordinates stopCoords = stop.getCoordinates();
                            GeoPosition stopPos = new GeoPosition(stopCoords.getLatitude(), stopCoords.getLongitude());
                            Point2D worldPos = map.getTileFactory().geoToPixel(stopPos, map.getZoom());
                            Point viewportTopLeft = map.getViewportBounds().getLocation();
                            
                            int x = (int)(worldPos.getX() - viewportTopLeft.x);
                            int y = (int)(worldPos.getY() - viewportTopLeft.y);
                            
                            Color baseColor;
                            if (normalizedTime < 0.3) {
                                baseColor = new Color(0, 255, 0); 
                            } else if (normalizedTime < 0.7) {
                                baseColor = new Color(255, 165, 0); 
                            } else {
                                baseColor = new Color(255, 0, 0); 
                            }
                            
                            int maxRadius = 40; 
                            
                            for (int i = maxRadius; i > 0; i -= 3) {
                                int alpha = (int)(40 * ((double)i / maxRadius) * zoomFactor);
                                alpha = Math.max(5, Math.min(alpha, 255)); 
                                
                                Color circleColor = new Color(baseColor.getRed(), baseColor.getGreen(), 
                                                            baseColor.getBlue(), alpha);
                                g.setColor(circleColor);
                                g.fillOval(x - i, y - i, i * 2, i * 2);
                            }
                        }
                        
                        // Student debugging
                        g.setColor(Color.BLACK);
                        g.drawString("Bus stops: " + stopArrivalTimes.size(), 10, 20);
                    }
                };
                
                mapViewer.setOverlayPainter(stopHeatmapPainter);
                mapViewer.repaint();
                
                System.out.println("Stop heatmap displayed with " + stopArrivalTimes.size() + " bus stops");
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
