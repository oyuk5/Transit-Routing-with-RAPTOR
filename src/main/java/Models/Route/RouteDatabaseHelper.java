package Models.Route;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import DB.DBManager;
import Models.Coordinates;
import Models.Stop;

public class RouteDatabaseHelper {
    private DBManager dbManager = new DBManager();

    public Coordinates getStopCoordinates(String stopId){
        Connection conn;
        try {
            conn = dbManager.connect();
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        String sql = "SELECT stop_lat, stop_lon FROM stops WHERE stop_id == ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, stopId);
            try (ResultSet rs = stmt.executeQuery()) {
                //System.out.println("query");
                if(rs.next()){
                    return new Coordinates(Double.parseDouble(rs.getString("stop_lat")), Double.parseDouble(rs.getString("stop_lon")));
                } else {
                    System.err.println("Id of stop not found");
                    throw new RuntimeException("Id of stop not found");
                }
            }
        }  catch (Exception e) {
            // TODO: handle exception
            System.err.println("SQL Error getting routes serving stops: " + e.getMessage());
            throw new RuntimeException("SQL Error getting routes serving stops");
        }
    }
    public Stop getStopNameAndCoordinates(String stopId){
        Connection conn;
        try {
            conn = dbManager.connect();
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        String sql = "SELECT stop_name, stop_lat, stop_lon FROM stops WHERE stop_id == ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, stopId);
            try (ResultSet rs = stmt.executeQuery()) {
                //System.out.println("query");
                if(rs.next()){
                    Coordinates coord = new Coordinates(Double.parseDouble(rs.getString("stop_lat")), Double.parseDouble(rs.getString("stop_lon")));
                    String name = rs.getString("stop_name");
                    return new Stop(stopId, name, coord);
                } else {
                    System.err.println("Id of stop not found");
                    throw new RuntimeException("Id of stop not found");
                }
            }
        }  catch (Exception e) {
            // TODO: handle exception
            System.err.println("SQL Error getting routes serving stops: " + e.getMessage());
            throw new RuntimeException("SQL Error getting routes serving stops");
        }
    }

    public RouteInfo getRouteInfo(String trip_id){

        
        Connection conn;
        try {
            conn = dbManager.connect();
        } catch (Exception e){
            throw new RuntimeException(e);
        }
        String sql = """
                SELECT routes.route_long_name, route_short_name, agency.agency_name, trips.trip_headsign FROM
                routes 
                JOIN agency ON routes.agency_id == agency.agency_id 
                JOIN trips ON routes.route_id == trips.route_id 
                WHERE trips.trip_id == ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, trip_id);
            try (ResultSet rs = stmt.executeQuery()) {
                //System.out.println("query");
                if(rs.next()){

                    String longName = rs.getString("route_long_name");
                    String shortName =  rs.getString("route_short_name");
                    String agencyName =  rs.getString("agency_name");
                    String headSign = rs.getString("trip_headsign");

                    return new RouteInfo(agencyName, shortName, longName, headSign);
                    
                } else {
                    System.err.println("Route info not found");
                    throw new RuntimeException("Id of stop not found");
                }
            }
        }  catch (Exception e) {
            // TODO: handle exception
            System.err.println("SQL Error getting routes serving stops: " + e.getMessage());
            throw new RuntimeException("SQL Error getting routes serving stops");
        }
    }
          
}
