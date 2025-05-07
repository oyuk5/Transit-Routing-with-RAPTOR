package Trips;

import DB.DBManager;
import DB.ZipToDatabase;
import models.Coordinates;
import models.Stop;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class FindStop {

    public static void main(String[] args) {
        FindStop findStop = new FindStop();
        try {
            ZipToDatabase zipToDatabase = new ZipToDatabase("gtfs.zip");
            findStop.CalculateWalkToStop(54.75848, 25.27229, 1000);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private DBManager dbManager = new DBManager();


    public ArrayList<Stop> CalculateWalkToStop(double lat, double lon, double radiusMeters) throws Exception {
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
                    Stop stop = new Stop(Integer.parseInt(rs.getString("stop_id")), rs.getString("stop_name"), coordinates);
                    stops.add(stop);
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL Error getting routes serving stops: " + e.getMessage());
        }

        return stops;
    }
}
