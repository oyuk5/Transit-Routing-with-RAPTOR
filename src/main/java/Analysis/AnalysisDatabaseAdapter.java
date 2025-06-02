package Analysis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import DB.DBManager;
import DB.SQL;
import Models.Coordinates;
import Models.Stop;

public class AnalysisDatabaseAdapter {
    private SQL sql;

    public AnalysisDatabaseAdapter() {
        
        this.sql = new SQL();
    }
    
    


    public List<Stop> getStops() throws SQLException{
        // Implementation for getting stops from the database
        String sqlRequest = "SELECT stop_id, stop_name, stop_lat, stop_lon FROM stops";
        

        PreparedStatement stmt = sql.getPreparedSQL(sqlRequest);
        ResultSet rs = stmt.executeQuery();

        List<Stop> stopList = new ArrayList<>();
        while(rs.next()) {
            String stopId = rs.getString("stop_id");
            String stopName = rs.getString("stop_name");
            //stopName = stopName.substring(1, stopName.length() - 1); // Remove quotes
            double stopLat = rs.getDouble("stop_lat");
            double stopLon = rs.getDouble("stop_lon");
            Coordinates coordinates = new Coordinates(stopLat, stopLon);
            Stop stop = new Stop(stopId, stopName, coordinates);
            stopList.add(stop);
        }
        stmt.close();
        rs.close();


        return stopList;
    }

    
    public Coordinates getMinimumCoordinates() throws SQLException{
         // Implementation for getting stops from the database
        String sqlRequest = "SELECT MIN(stop_lat) AS stop_lat, MIN(stop_lon)AS stop_lon FROM stops";
        
        Coordinates coordinates = null;
        PreparedStatement stmt = sql.getPreparedSQL(sqlRequest);
        ResultSet rs = stmt.executeQuery();

        
        if(rs.next()) {
            double stopLat = rs.getDouble("stop_lat");
            double stopLon = rs.getDouble("stop_lon");
            coordinates = new Coordinates(stopLat, stopLon); 
        } else {
            System.err.println("Minimum stop not found");
            throw new RuntimeException("Minimum stop not found");
        }
        stmt.close();
        rs.close();
        return coordinates;
    }
    public Coordinates getMaximumCoordinates() throws SQLException{
         // Implementation for getting stops from the database
        String sqlRequest = "SELECT MAX(stop_lat) AS stop_lat, MAX(stop_lon)AS stop_lon FROM stops";
        
        Coordinates coordinates = null;
        PreparedStatement stmt = sql.getPreparedSQL(sqlRequest);
        ResultSet rs = stmt.executeQuery();

        
        if(rs.next()) {
            double stopLat = rs.getDouble("stop_lat");
            double stopLon = rs.getDouble("stop_lon");
            coordinates = new Coordinates(stopLat, stopLon); 
        } else {
            System.err.println("Minimum stop not found");
            throw new RuntimeException("Minimum stop not found");
        }
        stmt.close();
        rs.close();
        return coordinates;
    }

    public String findStopID(Coordinates coord, String tripId) throws SQLException{
         // Implementation for getting stops from the database
        String sqlRequest =
            """
            SELECT stop_id 
            FROM stops
            WHERE ABS(stop_lat - ?) < 0.0001
            AND ABS(stop_lon - ?) < 0.0001
            AND stop_id IN 
            (SELECT stop_id 
            FROM stop_times
            WHERE trip_id = ?)
            """;
        double lat = coord.getLatitude();
        double lon = coord.getLongitude();
        PreparedStatement stmt = sql.getPreparedSQL(sqlRequest);

        stmt.setDouble(1, lat);
        stmt.setDouble(2, lon);
        stmt.setString(3, tripId);
        String id = "";
        ResultSet rs = stmt.executeQuery();

        
        if(rs.next()) {
            id = rs.getString("stop_id");
        } else {
            System.err.println("Minimum stop not found");
            throw new RuntimeException("Stop not found");
        }
        stmt.close();
        rs.close();
        return id;
    }
}
