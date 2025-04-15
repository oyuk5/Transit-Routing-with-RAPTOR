package Trips;

import DB.DBManager;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class FindTrips extends DBManager{

    public static void main(String[] args) {
        Connection conn;
        try {
            conn = new DBManager().connect();
        } catch (Exception e){
            throw new RuntimeException(e);
        }

        if(conn != null){
            ArrayList<StopTrip> earliestTrip;
            try {
                LocalDateTime startTime = LocalDateTime.now();
                LocalDateTime endTime = LocalDateTime.of(2025, 4, 15, 18, 30);
                earliestTrip = findTrip(conn, "8262", startTime, endTime);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }

            for(StopTrip stopTrip : earliestTrip){
                System.out.println(stopTrip.toString());
            }
        }
    }

    public static ArrayList<StopTrip> findTrip(Connection conn, String stopId, LocalDateTime start, LocalDateTime end) throws SQLException {
        ArrayList<StopTrip> trips = new ArrayList<>();

        String day = start.getDayOfWeek().toString().toLowerCase();
        String startTime = start.toLocalTime().toString();
        String endTime = end.toLocalTime().toString();

        String sql = "SELECT s.departure_time, s.arrival_time,  s.trip_id " +
                "FROM stop_times s " +
                "JOIN trips t ON s.trip_id = t.trip_id " +
                "JOIN calendar c ON t.service_id = c.service_id " +
                "WHERE s.stop_id = ? " +
                "AND c." + day + " = 1 " +
                "AND s.departure_time >= ? " +
                "AND s.departure_time <= ? " +
                "ORDER BY s.departure_time ASC ";

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, stopId);
        stmt.setString(2, startTime);
        stmt.setString(3, endTime);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) {
            StopTrip stopTrip = new StopTrip(rs.getString("trip_id"), rs.getString("arrival_time"), rs.getString("departure_time"));
            trips.add(stopTrip);
        }
        stmt.close();
        conn.close();
        return trips;
    }
}
