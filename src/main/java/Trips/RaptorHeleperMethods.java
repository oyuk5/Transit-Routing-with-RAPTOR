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

        
        //Finds all routes serving a given set of stops.
        protected Map<String, Set<String>> getRoutesServingStops(Set<String> stops) throws SQLException {
            Map<String, Set<String>> routeToStopsMap = new HashMap<>();
            if (stops == null || stops.isEmpty()) {
                return routeToStopsMap; // Return empty map if no stops provided
            }

            StringBuilder builder = new StringBuilder();
            for (int i = 0; i < stops.size(); i++) {
                builder.append(i == 0 ? "?" : ",?");
            }

            String sql = "SELECT DISTINCT t.route_id, st.stop_id " +
                         "FROM stop_times st JOIN trips t ON st.trip_id = t.trip_id " +
                         "WHERE st.stop_id IN (" + builder.toString() + ")";

            try (PreparedStatement pstmt = this.connection.prepareStatement(sql)) {
                 // Set fetch size for potentially large results (tune based on driver/DB)
                pstmt.setFetchSize(1000);
                int i = 1;
                for (String stopId : stops) {
                    pstmt.setString(i++, stopId);
                }

                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        String routeId = rs.getString("route_id");
                        String stopId = rs.getString("stop_id");
                        // Group stops by route
                        routeToStopsMap.computeIfAbsent(routeId, k -> new HashSet<>()).add(stopId);
                    }
                }
            } catch (SQLException e) {
                System.err.println("SQL Error getting routes serving stops: " + e.getMessage());
            }
            return routeToStopsMap;
        }

        
          //Checks if any arrival times were improved in round k compared to k-1.
         protected boolean wereAnyTimesImproved(int k) {
             if (k <= 0 || !earliestArrivalTimes.containsKey(k) || !earliestArrivalTimes.containsKey(k-1)) {
                 return false; // Cannot compare if rounds don't exist
             }
             Map<String, Integer> timesK = earliestArrivalTimes.get(k);
             Map<String, Integer> timesKminus1 = earliestArrivalTimes.get(k-1);

             for (Map.Entry<String, Integer> entryK : timesK.entrySet()) {
                 String stopId = entryK.getKey();
                 int timeK = entryK.getValue();
                 int timeKminus1 = timesKminus1.getOrDefault(stopId, INFINITY);

                 if (timeK < timeKminus1) {
                    return true; // Found an improvement
                 }
             }
             for (String stopId : timesK.keySet()) {
                 if (!timesKminus1.containsKey(stopId) && timesK.get(stopId) != INFINITY) {
                     return true; // Reached a new stop
                 }
             }

             return false; // No improvement found
         }
}