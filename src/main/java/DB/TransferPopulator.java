package DB;
import RoutingAlgorithm.Utils.Distance.DistanceCalculator;
import RoutingAlgorithm.Utils.Distance.MetersCalculator;
import RoutingAlgorithm.Utils.Walk.Walk;
import RoutingAlgorithm.Utils.Walk.WalkingMeters;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TransferPopulator extends SQL {

    private static final int MAX_TRANSFER_TIME_SECONDS = 15 * 60; 

    public void populateTransfersTable(Connection conn) throws SQLException {
        List<Stop> stops = loadStops(conn);
        insertWalkingTransfers(conn, stops);
    }

    private static class Stop {
        final String id;
        final double lat, lon;

        Stop(String id, double lat, double lon) {
            this.id = id;
            this.lat = lat;
            this.lon = lon;
        }
    }



    private List<Stop> loadStops(Connection conn) throws SQLException {
        List<Stop> stops = new ArrayList<>();
        String sql = "SELECT stop_id, stop_lat, stop_lon FROM stops";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stops.add(new Stop(
                    rs.getString("stop_id"),
                    rs.getDouble("stop_lat"),
                    rs.getDouble("stop_lon")
                ));
            }
        }
        return stops;
    }

    private void insertWalkingTransfers(Connection conn, List<Stop> stops) throws SQLException {
        String insertWalking = """
            INSERT INTO transfers (stop_id_start, stop_id_end, transfer_time)
            VALUES (?, ?, ?);
        """;
        
        boolean originalAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        
        try (PreparedStatement ps = conn.prepareStatement(insertWalking)) {
            int batchCount = 0;
            int totalTransfers = 0;
            
            for (int i = 0; i < stops.size(); i++) {
                Stop a = stops.get(i);
                for (int j = i + 1; j < stops.size(); j++) {
                    Stop b = stops.get(j);
                    DistanceCalculator DC = new MetersCalculator(a.lat, a.lon, b.lat, b.lon);
                    double distance = DC.getDistance();
                    Walk walk = new WalkingMeters(distance);
                    double transferTime = walk.getTime();
                    
                    if (transferTime <= MAX_TRANSFER_TIME_SECONDS && transferTime > 0) {
                        ps.setString(1, a.id);
                        ps.setString(2, b.id);
                        ps.setDouble(3, transferTime);
                        ps.addBatch();
                        
                        ps.setString(1, b.id);
                        ps.setString(2, a.id);
                        ps.setDouble(3, transferTime);
                        ps.addBatch();
                        
                        batchCount += 2;
                        totalTransfers += 2;
                        
                        if (batchCount >= 1000) {
                            ps.executeBatch();
                            conn.commit();
                            batchCount = 0;
                        }
                    }
                }
            }
            
            if (batchCount > 0) {
                ps.executeBatch();
                conn.commit();
            }
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(originalAutoCommit);
        }
    }
}