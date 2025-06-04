package GUI.Utilities;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import DB.SQL;
import Models.Coordinates;
import Models.Stop;

public class DatabaseAdapterGUI {
    
    private SQL sql;

    public DatabaseAdapterGUI() {
        this.sql = new SQL();
    }
    
    


    public List<Stop> getStops() throws SQLException{
        // Implementation for getting stops from the database
        String sqlRequest = "SELECT stop_id, stop_name, stop_lat, stop_lon FROM stops";
    
        ResultSet rs = sql.getPreparedResultSet(sqlRequest);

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
        rs.close();


        return stopList;
    }

    public List<Coordinates> getCoordinatesOnRoute(String tripId, Coordinates start, Coordinates finish){
        // First check if this trip has shape data
        String checkShapeQuery = "SELECT shape_id FROM trips WHERE trip_id = ? AND shape_id IS NOT NULL";
        String shapeId = null;
        
        try(PreparedStatement checkStmt = sql.getPreparedSQL(checkShapeQuery)) {
            checkStmt.setString(1, tripId);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next()) {
                    shapeId = rs.getString("shape_id");
                }
            }
        } catch (Exception e) {
            System.err.println("Error checking for shape data: " + e.getMessage());
            return new ArrayList<>(); // Return empty list if no shape data
        }
        
        // If no shape data available, return empty list
        if (shapeId == null) {
            System.out.println("No shape data available for trip: " + tripId);
            return new ArrayList<>();
        }
        
        String sqlRequest = """
                SELECT s.shape_pt_lat, s.shape_pt_lon FROM trips t
                JOIN shapes s ON s.shape_id = t.shape_id
                WHERE t.trip_id = ? 
                AND s.shape_id IS NOT NULL
                AND s.shape_pt_sequence >
                (SELECT s.shape_pt_sequence FROM trips t
                JOIN shapes s ON s.shape_id = t.shape_id
                WHERE t.trip_id = ? and ABS(s.shape_pt_lat - ?) < 0.0001 and ABS(s.shape_pt_lon - ?) < 0.0001) 
                AND s.shape_pt_sequence <
                (SELECT s.shape_pt_sequence FROM trips t
                JOIN shapes s ON s.shape_id = t.shape_id
                WHERE t.trip_id = ? and ABS(s.shape_pt_lat - ?) < 0.0001 and ABS(s.shape_pt_lon - ?) < 0.0001)
                ORDER BY s.shape_pt_sequence;
                """;

        List<Coordinates> coordBetween = new ArrayList<>();
        double start_lat = start.getLatitude();
        double start_lon = start.getLongitude();
        double finish_lat = finish.getLatitude();
        double finish_lon = finish.getLongitude();
        
        try(PreparedStatement stmt = sql.getPreparedSQL(sqlRequest)) {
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
            System.err.println("SQL Error getting coordinates on route: " + e.getMessage());
            // Return empty list instead of throwing exception
            return new ArrayList<>();
        }

        return coordBetween;
    }

    public Coordinates getMinimumCoordinates() throws SQLException{
         // Implementation for getting stops from the database
        String sqlRequest = "SELECT MIN(stop_lat) AS stop_lat, MIN(stop_lon)AS stop_lon FROM stops";
        
        Coordinates coordinates = null;
        ResultSet rs = sql.getPreparedResultSet(sqlRequest);

        if(rs.next()) {
            double stopLat = rs.getDouble("stop_lat");
            double stopLon = rs.getDouble("stop_lon");
            coordinates = new Coordinates(stopLat, stopLon); 
        } else {
            System.err.println("Minimum stop not found");
            throw new RuntimeException("Minimum stop not found");
        }
        rs.close();
        return coordinates;
    }
    public Coordinates getMaximumCoordinates() throws SQLException{
         // Implementation for getting stops from the database
        String sqlRequest = "SELECT MAX(stop_lat) AS stop_lat, MAX(stop_lon) AS stop_lon FROM stops";
        
        Coordinates coordinates = null;
        ResultSet rs = sql.getPreparedResultSet(sqlRequest);
        
        if(rs.next()) {
            double stopLat = rs.getDouble("stop_lat");
            double stopLon = rs.getDouble("stop_lon");
            coordinates = new Coordinates(stopLat, stopLon); 
        } else {
            System.err.println("Minimum stop not found");
            throw new RuntimeException("Minimum stop not found");
        }
        rs.close();
        return coordinates;
    }
}
