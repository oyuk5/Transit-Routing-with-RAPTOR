package Analysis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import DB.DBManager;
import Models.Coordinates;
import Models.Stop;

public class AnalysisDatabaseAdapter {
    private Connection conn;

    public AnalysisDatabaseAdapter() {
        
        try {
            conn = new DBManager().connect();
        } catch (Exception e){
            throw new RuntimeException(e);
        }
    }
    
    


    public List<Stop> getStops() throws SQLException{
        // Implementation for getting stops from the database
        if(conn == null){
            throw new RuntimeException("Connection is null");
        }
        String sqlRequest = "SELECT stop_id, stop_name, stop_lat, stop_lon FROM stops";
        

        PreparedStatement stmt = conn.prepareStatement(sqlRequest);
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
        if(conn == null){
            throw new SQLException("Connection is null");
        }
        String sqlRequest = "SELECT MIN(stop_lat) AS stop_lat, MIN(stop_lon)AS stop_lon FROM stops";
        
        Coordinates coordinates = null;
        PreparedStatement stmt = conn.prepareStatement(sqlRequest);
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
        if(conn == null){
            throw new SQLException("Connection is null");
        }
        String sqlRequest = "SELECT MAX(stop_lat) AS stop_lat, MAX(stop_lon)AS stop_lon FROM stops";
        
        Coordinates coordinates = null;
        PreparedStatement stmt = conn.prepareStatement(sqlRequest);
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
        if(conn == null){
            throw new SQLException("Connection is null");
        }
        String sqlRequest =
            """
            SELECT stop_id 
            FROM stops
            WHERE stop_lat = ?
            AND stop_lon = ?
            AND stop_id IN 
            (SELECT stop_id 
            FROM stop_times
            WHERE trip_id = ?)
            """;
        double lat = coord.getLatitude();
        double lon = coord.getLongitude();
        PreparedStatement stmt = conn.prepareStatement(sqlRequest);

        stmt.setDouble(1, lat);
        stmt.setDouble(2, lon);
        stmt.setString(3, tripId);
        String id = "";
        ResultSet rs = stmt.executeQuery();

        
        if(rs.next()) {
            id = rs.getString(0);
        } else {
            System.err.println("Minimum stop not found");
            throw new RuntimeException("Stop not found");
        }
        stmt.close();
        rs.close();
        return id;
    }
}
