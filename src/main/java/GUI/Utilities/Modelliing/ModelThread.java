package GUI.Utilities.Modelliing;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.*;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.painter.Painter;

import Analysis.Model;
import Analysis.RandomPoint.PointStrategy;
import GUI.Utilities.MediatorGUI;
import GUI.Utilities.Waypoint.MyWaypoint;
import Models.Coordinates;
import Models.Stop;
import Models.Route.RouteResult;
import Models.Route.RouteStep;
import Models.Route.RouteStepRide;

public class ModelThread extends Thread {

    private boolean running;
    private MediatorGUI mediator;
    private List<Stop> allStops;
    private List<Stop> closedStops;
    private PointStrategy strategy;
    private Model model;
    private HashMap<String, Integer> count;
    private Random random = new Random();

    public ModelThread(MediatorGUI mediatorGUI,List<Stop> allStops, List<Stop> closedStops, PointStrategy strategy){
        this.mediator = mediatorGUI;
        this.strategy = strategy;
        this.allStops = allStops;
        this.closedStops = closedStops;
        model = new Model(mediatorGUI.getRaptorBuild(), strategy);
    }
    
    
    @Override
    public void run() {
        running = true;
        count = new HashMap<>();
        int iter = 0;
        int limit = 10;
        for(Stop stop:allStops){
            count.put(stop.getStopId(), 0);
             if(closedStops.contains(stop)){
                mediator.getController().addWaypointWIthoutUpdate(stop.getStopId(), new MyWaypoint(stop.getCoordinates(), Color.BLACK));
            } else {
                mediator.getController().addWaypointWIthoutUpdate(stop.getStopId(), new MyWaypoint(stop.getCoordinates(), Color.WHITE));
            }
        }
        mediator.getController().clearAdditionalPainters();
        mediator.getController().updateOverlayPainter();
        while(running){
            RouteResult route;
            Coordinates start = strategy.randomPoint();
            Coordinates end = strategy.randomPoint();
            String time = (random.nextInt(24)) + ":" + random.nextInt(60);
            try {
                route = mediator.getRaptorBuild().run(start, end, time);
                countRoute(count, route);
                drawPoints(start, end);
            } catch (Exception e) {
                System.out.println("Cannot build a random route: " + e);
                break;
            }
            iter++;
            if(iter>limit){
                iter-=limit;
                limit+=2;
                mediator.getController().updateOverlayPainter();
            }
            
        }
    }

    public void stopRunning() {
        running = false;
    }

    public void printCount(){
        Map<String, Integer> sortedMap = count.entrySet()
            .stream()
            .sorted(Map.Entry.comparingByValue()) // Use .reversed() for descending
            .collect(
                LinkedHashMap::new,
                (m, e) -> m.put(e.getKey(), e.getValue()),
                LinkedHashMap::putAll
            );
        for (String stopId : sortedMap.keySet()) {    
            System.err.println("StopId: " + stopId + ", usage count: " + count.get(stopId));
        }
    }

     private void countRoute(HashMap<String, Integer> info, RouteResult route){
        boolean lastRide = false;
        Coordinates lastCoord = null;
        for (RouteStep step : route.getList()){
            if(step.getMode().equals("walk")){
                lastRide = false;
    
            } else {

                RouteStepRide ridestep = (RouteStepRide) step;
                if(!lastRide){
                    try{
                        String id = model.getDatabase().findStopID(lastCoord, ridestep.getTripId());
                        int count = info.get(id) + 1;
                        info.replace(id, count);
                        recolor(id, lastCoord, count);
                    } catch (Exception e){
                        System.err.println("StopId not found for " + lastCoord + " " + ridestep.getTripId());
                    }
                }
                try{
                    String id = model.getDatabase().findStopID(ridestep.getTo(), ridestep.getTripId());
                    int count = info.get(id) + 1;
                    info.replace(id, count);
                    recolor(id, ridestep.getTo(), count);
                } catch (Exception e){
                    System.err.println("StopId not found for " + lastCoord + " " + ridestep.getTripId());
                }
                
                lastRide = true;

            }
            lastCoord = step.getTo();
        }
    }
    private void recolor(String id, Coordinates coord, int n){
        Color color = Color.WHITE;
        if(n == 0){
            color = Color.WHITE;
        } else if(n < 5){
            color = Color.GREEN;
        } else if (n < 15){
            color = Color.YELLOW;
        } else if (n<50){
            color = Color.ORANGE;
        } else {
            color = Color.RED;
        }
        mediator.getController().addWaypointWIthoutUpdate(id, new MyWaypoint(coord, color));
    }

    private void drawPoints(Coordinates start, Coordinates end){
        
        Painter<JXMapViewer> startPainter = new DotPainter(start, mediator);
        Painter<JXMapViewer> endPainter = new DotPainter(end, mediator);

        mediator.getController().addAdditionalPainterwithoutUpdate(startPainter);
        mediator.getController().addAdditionalPainterwithoutUpdate(endPainter);
    }
}
