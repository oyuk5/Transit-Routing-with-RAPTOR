package RoutingAlgorithm;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;

import DB.DBManager;
import RoutingAlgorithm.DisplayPath.Display;
import RoutingAlgorithm.Raptor.RaptorAlgorithm;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Utils.FindStop;
import RoutingAlgorithm.Utils.Time.TimeUtils;
import RoutingAlgorithm.DataModels.TransitData;
import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Stop;

public class RaptorBuild {
    private final DBManager dbManager = new DBManager();
    private final TimeUtils timeUtils = new TimeUtils();
    private  TransitData transitData;
    public RaptorBuild() throws Exception {
        Connection conn = dbManager.connect();
        this.transitData = new TransitData(conn);
    }


    public RouteResult run(Coordinates source, Coordinates target, String departureTime) throws Exception{


        FindStop findStop = new FindStop();

        boolean justWalk = true;
        int fullWalkTimeSec = (int)(timeUtils.timeToSeconds(departureTime) + findStop.CalculateWalkToEnd(source.getLatitude(), source.getLongitude(), target.getLatitude(), target.getLongitude()));

        ArrayList<Stop> startStops, destinationStops;
        
        startStops = findStop.CalculateAroundStops(source.getLatitude(), source.getLongitude(), 5000);
        destinationStops = findStop.CalculateAroundStops(target.getLatitude(), target.getLongitude(), 5000);

        departureTime += ":00";
        HashMap<Stop, Integer> startStopTimes = new HashMap<>();
        for (Stop stop : startStops) {
            int departureTimeSec =(int)(timeUtils.timeToSeconds(departureTime) + findStop.CalculateWalkToStop(stop, source.getLatitude(), source.getLongitude()));
            startStopTimes.put(stop, departureTimeSec);
            if(departureTimeSec < fullWalkTimeSec && fullWalkTimeSec > 300) {
                justWalk = false;
            }
        }
        Display displayPath = new Display();
        if(justWalk == false){
            RaptorAlgorithm raptor = new RaptorAlgorithm(transitData);
            raptor.run(startStopTimes, departureTime);
            BaseStructures baseStructures = new BaseStructures();
            int maxRoundsUsedByAlgorithm = baseStructures.MAX_ROUNDS;
            return displayPath.pathForCoordinateFinish(destinationStops,maxRoundsUsedByAlgorithm, source, timeUtils.timeToSeconds(departureTime), target, findStop);
        }
        else {
            return displayPath.pathForWalking(destinationStops, source, timeUtils.timeToSeconds(departureTime), target, fullWalkTimeSec);
        }
        
    }

}
