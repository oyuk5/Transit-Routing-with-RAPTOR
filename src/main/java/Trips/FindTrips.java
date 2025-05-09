package Trips;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;

import DB.DBManager;
import Trips.Utils.TimeUtils;
import models.Coordinates;
import models.Stop;

public class FindTrips{
    private final DBManager dbManager = new DBManager();
    private final TimeUtils timeUtils = new TimeUtils();


    public void example() throws Exception {
        Connection conn;
        try {
            conn = dbManager.connect();
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        double lat1 = 54.75848;
        double lon1 = 25.27229;
        double lat2 = 54.8;
        double lon2 = 25.2;
        

        String departureTimeByWalk = "12:42:00";

        FindStop findStop = new FindStop();
        Coordinates coordinates1 = new Coordinates(lat1, lon1);
        Coordinates coordinates2 = new Coordinates(lat2, lon2);
        ArrayList<Stop> startStops = findStop.CalculateAroundStops(lat1, lon1, 5000);
        ArrayList<Stop> destinationStops = findStop.CalculateAroundStops(lat2, lon2, 5000);
        HashMap<Stop, Integer> startStopTimes = new HashMap<>();
        for (Stop stop : startStops) {
            int departureTimeSec =(int)(timeUtils.timeToSeconds(departureTimeByWalk) + findStop.CalculateWalkToStop(stop, lat1, lon1));
            startStopTimes.put(stop, departureTimeSec);
        }

        RaptorAlgorithm raptor = new RaptorAlgorithm(conn);
        raptor.run(startStopTimes,departureTimeByWalk);
        BaseStructuresForRaptor baseStructures = new BaseStructuresForRaptor();
        int maxRoundsUsedByAlgorithm = baseStructures.MAX_ROUNDS;
        DisplayPath displayPath = new DisplayPath();
        displayPath.printPathForCoordinateFinish(destinationStops,maxRoundsUsedByAlgorithm, coordinates1, timeUtils.timeToSeconds(departureTimeByWalk), coordinates2, findStop);
    }
}
