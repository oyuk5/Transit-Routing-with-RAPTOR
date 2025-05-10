package GUI.Utilities;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import DB.DBManager;
import models.Coordinates;
import models.Stop;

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
            stopName = stopName.substring(1, stopName.length() - 1); // Remove quotes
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
}
