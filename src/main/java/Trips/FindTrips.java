package Trips;

import java.sql.Connection;
import java.util.ArrayList;

import DB.DBManager;
import Trips.Utils.TimeUtils;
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
        String originStopId = "10539";
        //OR
        double lat = 54.75848;
        double lon = 25.27229;
        String destinationStopId = "6650";

        String departureTimeByWalk = "04:42:00";

        FindStop findStop = new FindStop();
        ArrayList<Stop> stops = findStop.CalculateAroundStops(lat, lon, 500);
        ArrayList<String> departureTimes = new ArrayList<>();
        for (Stop stop : stops) {
            double departureTimeSec = timeUtils.timeToSeconds(departureTimeByWalk) + findStop.CalculateWalkToStop(stop, lat, lon);
            String departureTime = timeUtils.formatTime((int) departureTimeSec);
            departureTimes.add(departureTime);

        }

        RaptorAlgorithm raptor = new RaptorAlgorithm(conn);
        raptor.run(originStopId, destinationStopId, departureTimeByWalk);
    }
}
