package Trips;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;

import DB.DBManager;
import Trips.Utils.TimeUtils;
import Trips.models.TransitData;
import models.Coordinates;
import models.RouteResult;
import models.Stop;
public class FindTrips{
    private final DBManager dbManager = new DBManager();
    private final TimeUtils timeUtils = new TimeUtils();
    private  TransitData transitData;
    public FindTrips() throws Exception {
        Connection conn = dbManager.connect();
        this.transitData = new TransitData(conn);
    }


    public RouteResult run(Coordinates source, Coordinates target, String departureTime) throws Exception{


        FindStop findStop = new FindStop();
        ArrayList<Stop> startStops, destinationStops;
        
        startStops = findStop.CalculateAroundStops(source.getLatitude(), source.getLongitude(), 5000);
        destinationStops = findStop.CalculateAroundStops(target.getLatitude(), target.getLongitude(), 5000);

        departureTime += ":00";
        HashMap<Stop, Integer> startStopTimes = new HashMap<>();
        for (Stop stop : startStops) {
            int departureTimeSec =(int)(timeUtils.timeToSeconds(departureTime) + findStop.CalculateWalkToStop(stop, source.getLatitude(), source.getLongitude()));
            startStopTimes.put(stop, departureTimeSec);
        }
        RaptorAlgorithm raptor = new RaptorAlgorithm(transitData);
        raptor.run(startStopTimes, departureTime);
        BaseStructuresForRaptor baseStructures = new BaseStructuresForRaptor();
        int maxRoundsUsedByAlgorithm = baseStructures.MAX_ROUNDS;
        DisplayPath displayPath = new DisplayPath();
        return displayPath.pathForCoordinateFinish(destinationStops,maxRoundsUsedByAlgorithm, source, timeUtils.timeToSeconds(departureTime), target, findStop);
    }

}
