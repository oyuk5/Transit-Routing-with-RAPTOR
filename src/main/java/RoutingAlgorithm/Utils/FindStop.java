package RoutingAlgorithm.Utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import DB.DBManager;
import RoutingAlgorithm.Utils.Distance.DistanceCalculator;
import RoutingAlgorithm.Utils.Distance.MetersCalculator;
import RoutingAlgorithm.Utils.Walk.Walk;
import RoutingAlgorithm.Utils.Walk.WalkingMeters;
import Models.Coordinates;
import Models.Stop;

public class FindStop {
    private DBManager dbManager = new DBManager();


    public ArrayList<Stop> CalculateAroundStops(double lat, double lon, double radiusMeters) throws Exception {
        ArrayList<Stop> stops = new ArrayList<>();
        Connection conn;
        try {
            conn = dbManager.connect();
        } catch (Exception e){
            throw new RuntimeException(e);
        }

        String sql = """
                SELECT *,
       (6371000 * 2 *\s
        ASIN(SQRT(
            POW(SIN(RADIANS(stop_lat - ?) / 2), 2) +
            COS(RADIANS(?)) * COS(RADIANS(stop_lat)) *
            POW(SIN(RADIANS(stop_lon - ?) / 2), 2)
        ))
       ) AS distance
FROM stops
WHERE (6371000 * 2 *\s
        ASIN(SQRT(
            POW(SIN(RADIANS(stop_lat - ?) / 2), 2) +
            COS(RADIANS(?)) * COS(RADIANS(stop_lat)) *
            POW(SIN(RADIANS(stop_lon - ?) / 2), 2)
        ))
      ) <= ?
ORDER BY distance ASC;

                    """;





        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, lat);
            stmt.setDouble(2, lat);
            stmt.setDouble(3, lon);
            stmt.setDouble(4, lat);
            stmt.setDouble(5, lat);
            stmt.setDouble(6, lon);
            stmt.setDouble(7, radiusMeters);

            try (ResultSet rs = stmt.executeQuery()) {
                System.out.println("query");
                while (rs.next()) {
                    Coordinates coordinates = new Coordinates(Double.parseDouble(rs.getString("stop_lat")), Double.parseDouble(rs.getString("stop_lon")));
                    Stop stop = new Stop(rs.getString("stop_id"), rs.getString("stop_name"), coordinates);
                    stops.add(stop);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error getting routes serving stops: " + e.getMessage());
        }

        return stops;
    }

    public double CalculateWalkToStop(Stop stop, double lat, double lon) {
        Coordinates stopCoordinates = stop.getCoordinates();
        DistanceCalculator distanceCalculator = new MetersCalculator(lat, lon, stopCoordinates.getLatitude(), stopCoordinates.getLongitude());
        double distance = distanceCalculator.getDistance();
        Walk walk = new WalkingMeters(distance);
        double time = walk.getTime();
        return time;
    }

    public double CalculateWalkToEnd(double lats, double lons, double late, double lone){
        DistanceCalculator distanceCalculator = new MetersCalculator(lats, lons, late, lone);
        double distance = distanceCalculator.getDistance();
        Walk walk = new WalkingMeters(distance);
        double time = walk.getTime();
        return time;
    }
}
