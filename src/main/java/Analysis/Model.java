package Analysis;

import java.util.HashMap;
import java.util.List;
import java.util.Random;

import Analysis.RandomPoint.PointStrategy;
import Models.Coordinates;
import Models.Stop;
import Models.Route.RouteResult;
import Models.Route.RouteStep;
import Models.Route.RouteStepRide;
import RoutingAlgorithm.RaptorBuild;

public class Model {

    private RaptorBuild algorithm;
    private PointStrategy strategy;
    private List<Stop> stoplist;
    private AnalysisDatabaseAdapter database;
    private Random random = new Random();


    public Model(RaptorBuild algorithm, PointStrategy strategy, AnalysisDatabaseAdapter database){
        this.algorithm = algorithm;
        this.strategy = strategy;
        this.database = database;
    }

    public Model(RaptorBuild algorithm, PointStrategy strategy){
        this.algorithm = algorithm;
        this.strategy = strategy;
        this.database = new AnalysisDatabaseAdapter();
    }

    public AnalysisDatabaseAdapter getDatabase() {
        return database;
    }

    public HashMap<String, Integer> countStopUsage(int n){

        HashMap<String, Integer> res = new HashMap<>();
        try {
            this.stoplist = database.getStops();
        } catch (Exception e) {
            System.err.println("No stops found");
            return res;
        }
        for(Stop stop:stoplist){
            res.put(stop.getStopId(), 0);
        }

        for(int i=0; i < n; i++){
            try {
                RouteResult route = generateRandomRoute();
                countRoute(res, route);
            } catch (Exception e) {
                System.err.println("Found error in algorithm: " + e);
            }
        }

        return res;
    }

    public void countRoute(HashMap<String, Integer> info, RouteResult route){
        boolean lastRide = false;
        Coordinates lastCoord = null;
        for (RouteStep step : route.getList()){
            if(step.getMode().equals("walk")){
                lastRide = false;
    
            } else {

                RouteStepRide ridestep = (RouteStepRide) step;
                if(!lastRide){
                    try{
                        String id = database.findStopID(lastCoord, ridestep.getTripId());
                        info.replace(id, info.get(id) + 1);
                    } catch (Exception e){
                        System.err.println("StopId not found for " + lastCoord + " " + ridestep.getTripId());
                    }
                }
                try{
                    String id = database.findStopID(ridestep.getTo(), ridestep.getTripId());
                    info.replace(id, info.get(id) + 1);
                } catch (Exception e){
                    System.err.println("StopId not found for " + lastCoord + " " + ridestep.getTripId());
                }
                
                lastRide = true;

            }
            lastCoord = step.getTo();
        }
    }

    public RouteResult generateRandomRoute() throws Exception{
        Coordinates start = strategy.randomPoint();
        Coordinates end = strategy.randomPoint();
        String time = (random.nextInt(24)) + ":" + random.nextInt(60);
        RouteResult res = algorithm.run(start, end, time);
        return res;
    }
}
