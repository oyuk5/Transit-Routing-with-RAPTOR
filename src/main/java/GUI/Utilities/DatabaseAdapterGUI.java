package GUI.Utilities;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import DB.DBManager;
import Models.Coordinates;
import Models.Stop;

public class DatabaseAdapterGUI {
    
    private Connection conn;

    public DatabaseAdapterGUI() {
        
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

    public List<Coordinates> getCoordinatesOnRoute(String tripId, Coordinates start, Coordinates finish){
        if(conn == null){
            throw new RuntimeException("Connection is null");
        }
        String sqlRequest = """
                SELECT s.shape_pt_lat, s.shape_pt_lon FROM trips t
                JOIN shapes s ON s.shape_id = t.shape_id
                WHERE t.trip_id = ? 
                AND s.shape_pt_sequence >
                (SELECT s.shape_pt_sequence FROM trips t
                JOIN shapes s ON s.shape_id = t.shape_id
                WHERE t.trip_id = ? and s.shape_pt_lat = ? and s.shape_pt_lon = ?) 
                AND s.shape_pt_sequence <
                (SELECT s.shape_pt_sequence FROM trips t
                JOIN shapes s ON s.shape_id = t.shape_id
                WHERE t.trip_id = ? and s.shape_pt_lat = ? and s.shape_pt_lon = ?)
                ORDER BY s.shape_pt_sequence;
                """;

        List<Coordinates> coordBetween = new ArrayList<>();
        double start_lat = start.getLatitude();
        double start_lon = start.getLongitude();
        double finish_lat = finish.getLatitude();
        double finish_lon = finish.getLongitude();
        
        try(PreparedStatement stmt = conn.prepareStatement(sqlRequest)) {
            stmt.setString(1, tripId);
            stmt.setString(2, tripId);
            stmt.setDouble(3, start_lat);
            stmt.setDouble(4, start_lon);
            stmt.setString(5, tripId);
            stmt.setDouble(6, finish_lat);
            stmt.setDouble(7, finish_lon);
            try (ResultSet rs = stmt.executeQuery()) {
                //System.out.println("query");
                while(rs.next()){
                    double lat = rs.getDouble("shape_pt_lat");
                    double lon = rs.getDouble("shape_pt_lon");
                    Coordinates coor = new Coordinates(lat, lon);
                    coordBetween.add(coor);
                } 
            }
        } catch (Exception e) {
            // TODO: handle exception
            System.err.println("SQL Error getting routes serving stops: " + e.getMessage());
            throw new RuntimeException("SQL Error getting routes serving stops");
        }

        return coordBetween;
    }

    public Coordinates getMinimumCoordinates() throws SQLException{
         // Implementation for getting stops from the database
        if(conn == null){
            throw new RuntimeException("Connection is null");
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
            throw new RuntimeException("Connection is null");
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
}
