package DB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TransferPopulator {

    private static final int MAX_TRANSFER_TIME_SECONDS = 20 * 60; 

    public void populateTransfersTable(Connection conn, double walkingSpeedMps) throws SQLException {
        List<Stop> stops = loadStops(conn);
        insertZeroCostTransfers(conn, stops);
        insertWalkingTransfers(conn, stops, walkingSpeedMps);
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

    private void insertZeroCostTransfers(Connection conn, List<Stop> stops) throws SQLException {
        String insertZeroCost = """
            INSERT INTO transfers (from_stop_id, to_stop_id, min_transfer_time)
            VALUES (?, ?, 0);
        """;
        
        boolean originalAutoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        
        try (PreparedStatement ps = conn.prepareStatement(insertZeroCost)) {
            int batchCount = 0;
            for (Stop stop : stops) {
                ps.setString(1, stop.id);
                ps.setString(2, stop.id);
                ps.addBatch();
                
                batchCount++;
                if (batchCount >= 1000) {
                    ps.executeBatch();
                    conn.commit();
                    batchCount = 0;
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

    private void insertWalkingTransfers(Connection conn, List<Stop> stops, double walkingSpeedMps) throws SQLException {
        String insertWalking = """
            INSERT INTO transfers (from_stop_id, to_stop_id, min_transfer_time)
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
                    double distance = haversine(a.lat, a.lon, b.lat, b.lon);
                    int transferTime = (int) Math.round(distance / walkingSpeedMps);
                    
                    if (transferTime <= MAX_TRANSFER_TIME_SECONDS) {
                        ps.setString(1, a.id);
                        ps.setString(2, b.id);
                        ps.setInt(3, transferTime);
                        ps.addBatch();
                        
                        ps.setString(1, b.id);
                        ps.setString(2, a.id);
                        ps.setInt(3, transferTime);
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

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS = 6_371_000; 
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS * c;
    }
}