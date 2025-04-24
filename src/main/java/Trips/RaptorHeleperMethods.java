package Trips;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class RaptorHeleperMethods extends BaseStructuresForRaptor {
        private Connection connection;
        public RaptorHeleperMethods(Connection connection) {
            this.connection = connection;
        }
        protected Map<String, Set<String>> getRoutesServingStops(Set<String> stops) throws SQLException {
        Map<String, Set<String>> routeToStopsMap = new HashMap<>();
        if (stops.isEmpty()) return routeToStopsMap;

        StringBuilder placeHolders = new StringBuilder();
        for (int i = 0; i < stops.size(); i++) placeHolders.append(i == 0 ? "?" : ",?");

        String sql = "SELECT DISTINCT t.route_id, st.stop_id " +
                     "FROM trips t JOIN stop_times st ON t.trip_id = st.trip_id " +
                     "WHERE st.stop_id IN (" + placeHolders.toString() + ")";

        try (PreparedStatement pstmt = this.connection.prepareStatement(sql)) {
            pstmt.setFetchSize(1000); 
            int i = 1;
            for (String stopId : stops) pstmt.setString(i++, stopId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    routeToStopsMap.computeIfAbsent(rs.getString("route_id"), x -> new HashSet<>())
                                   .add(rs.getString("stop_id"));
                }
            }
        }
        return routeToStopsMap;
    }

    protected boolean didTransfersImprove(int k) {
        if (k <= 0) return false;
        Map<String, Integer> timesK = earliestArrivalTimes.get(k);
        Map<String, Integer> timesKminus1 = earliestArrivalTimes.get(k-1);
        for (Map.Entry<String, Integer> entry : timesK.entrySet()) {
            if (entry.getValue() < timesKminus1.getOrDefault(entry.getKey(), INFINITY)) {
            }
        }
        return !markedStops.get(k).isEmpty();
    }

    
}
