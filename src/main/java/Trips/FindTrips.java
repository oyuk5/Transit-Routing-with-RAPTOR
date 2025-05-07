package Trips;

import java.sql.Connection;
import java.util.ArrayList;
import DB.DBManager;
import models.Stop;

public class FindTrips{
    private final DBManager dbManager = new DBManager();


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

        String departureTime = "04:42:00";

        FindStop findStop = new FindStop();
        ArrayList<Stop> stops = findStop.CalculateWalkToStop(lat, lon, 500);
        System.out.println(stops.size());

        RaptorAlgorithm raptor = new RaptorAlgorithm(conn);
        raptor.run(originStopId, destinationStopId, departureTime);
    }
}
