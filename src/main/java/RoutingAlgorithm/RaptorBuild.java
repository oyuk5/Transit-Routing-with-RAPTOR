package RoutingAlgorithm;

import java.util.ArrayList;
import java.util.HashMap;

import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Stop;
import RoutingAlgorithm.DataModels.TransitData;
import RoutingAlgorithm.DisplayPath.Display;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Raptor.RaptorAlgorithm;
import RoutingAlgorithm.Utils.FindStop;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class RaptorBuild {
    private final TimeUtils timeUtils = new TimeUtils();
    private final TransitData transitData;
    public RaptorBuild() throws Exception {
        this.transitData = new TransitData();
    }


    public RouteResult run(Coordinates source, Coordinates target, String departureTime) throws Exception{

        departureTime += ":00";
        FindStop findStop = new FindStop();

        boolean justWalk = true;
        int fullWalkTimeSec = (int)(timeUtils.timeToSeconds(departureTime) + findStop.CalculateWalkToEnd(source.getLatitude(), source.getLongitude(), target.getLatitude(), target.getLongitude()));

        ArrayList<Stop> startStops, destinationStops;
        
        startStops = findStop.CalculateAroundStops(source.getLatitude(), source.getLongitude(), 5000);
        destinationStops = findStop.CalculateAroundStops(target.getLatitude(), target.getLongitude(), 5000);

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
            return displayPath.getCoordinatePath().pathForCoordinateFinish(destinationStops,maxRoundsUsedByAlgorithm, source, timeUtils.timeToSeconds(departureTime), target, findStop);
        }
        else {
            return displayPath.pathForWalking(source, timeUtils.timeToSeconds(departureTime), target, fullWalkTimeSec);
        }
        
    }

}
