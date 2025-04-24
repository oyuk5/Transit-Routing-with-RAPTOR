package Trips;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class RaptorAlgorithm extends BaseStructuresForRaptor {

    private Connection connection;
    private TimeUtils timeUtils = new TimeUtils();

    private final int MAX_ROUNDS = 5;
    private final int INFINITY = Integer.MAX_VALUE;
    RaptorHeleperMethods raptorHeleperMethods;
    DisplayPath displayPath;

    public RaptorAlgorithm(Connection connection) {
        this.connection = connection;
        raptorHeleperMethods = new RaptorHeleperMethods(connection);
        displayPath = new DisplayPath(connection);

    }

    public void run(String originStopId, String destinationStopId, String departureTimeStr) {
        try {
            int departureTimeSeconds = timeUtils.timeToSeconds(departureTimeStr);
            if (departureTimeSeconds == INFINITY) {
                System.err.println("Wrong input time format");
                return;
            }
            initialize(originStopId, departureTimeSeconds);
            // main loop
            for (int i = 1; i <= MAX_ROUNDS; i++) {
                System.out.println("\n---Round " + i + " ---");

                Set<String> previousMarkedStops = markedStops.getOrDefault(i - 1, Collections.emptySet());
                if (previousMarkedStops.isEmpty()) {
                    System.out.println("No stops were found in the previous round. Stopping");
                    break;
                }

                earliestArrivalTimes.put(i, new HashMap<>(earliestArrivalTimes.get(i - 1)));
                markedStops.put(i, new HashSet<>());
                predecessors.put(i, new HashMap<>(predecessors.get(i - 1)));

                // Step 1: Find routes serving the marked stops
                Map<String, Set<String>> routesToProcess = raptorHeleperMethods
                        .getRoutesServingStops(previousMarkedStops);
                System.out.println("Found " + routesToProcess.size() + " routes");

                // Step 2: Process each route
                for (Map.Entry<String, Set<String>> entry : routesToProcess.entrySet()) {
                    processRoute(i, entry.getKey(), entry.getValue());
                }

                // Step 3: Apply transfers
                System.out.println("Applying transfers");
                applyTransfers(i);

                int destTimeK = earliestArrivalTimes.get(i).getOrDefault(destinationStopId, INFINITY);
                int destTimeKminus1 = earliestArrivalTimes.get(i - 1).getOrDefault(destinationStopId, INFINITY);
                if (destTimeK < destTimeKminus1) {
                    System.out.println("Arrival time improved in round " + i + ": " + timeUtils.formatTime(destTimeK));
                } else if (i > 1 && markedStops.get(i).isEmpty() && !raptorHeleperMethods.didTransfersImprove(i)) {
                    System.out.println("Arrival time did not improve in round " + i + ". Stopping.");
                    break;
                }
            }

            // Results
            displayPath.printPath(destinationStopId, MAX_ROUNDS, originStopId);

        } catch (SQLException e) {
            System.err.println("Error in SQL" + e.getMessage());
            e.printStackTrace();
        }
    }

    // Initialization method to set time for all stops to INFINITY and place origin
    // stop in the marked stops set
    private void initialize(String originStopId, int departureTimeSeconds) throws SQLException {
        Map<String, Integer> initialTimes = new HashMap<>();
        String sql = "SELECT stop_id FROM stops";
        try (Statement stmt = this.connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                initialTimes.put(rs.getString("stop_id"), INFINITY);
            }
        }
        if (!initialTimes.containsKey(originStopId)) {
            throw new IllegalArgumentException("Stop ID " + originStopId + "is not found in the database.");
        }

        initialTimes.put(originStopId, departureTimeSeconds);
        earliestArrivalTimes.put(0, initialTimes);

        Map<String, JourneySegment> initialPredecessors = new HashMap<>();
        initialPredecessors.put(originStopId, new JourneySegment(null, null, false, departureTimeSeconds));
        predecessors.put(0, initialPredecessors);

        Set<String> initialMarkedStops = new HashSet<>();
        initialMarkedStops.add(originStopId);
        markedStops.put(0, initialMarkedStops);
    }

    private void processRoute(int k, String routeId, Set<String> markedStopsOnRoute) throws SQLException {
        String sql = "SELECT st.trip_id, st.stop_id, st.stop_sequence, st.arrival_time, st.departure_time " +
                "FROM stop_times st JOIN trips t ON st.trip_id = t.trip_id " +
                "WHERE t.route_id = ? " +
                "ORDER BY st.trip_id, st.stop_sequence";

        try (PreparedStatement pstmt = this.connection.prepareStatement(sql)) {
            pstmt.setString(1, routeId);
            pstmt.setFetchSize(500);
            try (ResultSet rs = pstmt.executeQuery()) {
                String onboardTripId = null;
                String boardedAtStop = null;

                while (rs.next()) {
                    String tripId = rs.getString("trip_id");
                    String stopId = rs.getString("stop_id");
                    int arrivalTimeSeconds = timeUtils.timeToSeconds(rs.getString("arrival_time"));
                    int departureTimeSeconds = timeUtils.timeToSeconds(rs.getString("departure_time"));

                    if (!tripId.equals(onboardTripId)) {
                        onboardTripId = null;
                        boardedAtStop = null;
                    }

                    if (markedStopsOnRoute.contains(stopId)) {
                        int earliestArrivalAtThisStop = earliestArrivalTimes.get(k - 1).getOrDefault(stopId, INFINITY);
                        if (departureTimeSeconds != INFINITY && earliestArrivalAtThisStop != INFINITY
                                && departureTimeSeconds >= earliestArrivalAtThisStop) {
                            if (onboardTripId == null) {
                                onboardTripId = tripId;
                                boardedAtStop = stopId;
                            }
                        }
                    }

                    if (tripId.equals(onboardTripId)) {
                        int currentBestArrivalTime = earliestArrivalTimes.get(k).getOrDefault(stopId, INFINITY);
                        if (arrivalTimeSeconds < currentBestArrivalTime) {
                            earliestArrivalTimes.get(k).put(stopId, arrivalTimeSeconds);
                            markedStops.get(k).add(stopId);
                            predecessors.get(k).put(stopId,
                                    new JourneySegment(boardedAtStop, tripId, false, arrivalTimeSeconds));
                        }
                    }
                }
            }
        }
    }

    private void applyTransfers(int k) throws SQLException {
        Queue<String> stopsToCheck = new LinkedList<>(markedStops.get(k));
        Set<String> processedInThisPhase = new HashSet<>(markedStops.get(k));

        String sql = "SELECT to_stop_id, min_transfer_time FROM transfers WHERE from_stop_id = ?";

        try (PreparedStatement pstmt = this.connection.prepareStatement(sql)) {
            while (!stopsToCheck.isEmpty()) {
                String fromStopId = stopsToCheck.poll();
                int arrivalAtFromStop = earliestArrivalTimes.get(k).getOrDefault(fromStopId, INFINITY);
                if (arrivalAtFromStop == INFINITY)
                    continue;

                pstmt.setString(1, fromStopId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        String toStopId = rs.getString("to_stop_id");
                        int transferTime = rs.getInt("min_transfer_time");
                        int arrivalAtToStopViaTransfer = arrivalAtFromStop + transferTime;
                        int currentBestArrivalAtToStop = earliestArrivalTimes.get(k).getOrDefault(toStopId, INFINITY);

                        if (arrivalAtToStopViaTransfer < currentBestArrivalAtToStop) {
                            earliestArrivalTimes.get(k).put(toStopId, arrivalAtToStopViaTransfer);
                            predecessors.get(k).put(toStopId,
                                    new JourneySegment(fromStopId, null, true, arrivalAtToStopViaTransfer));
                            if (processedInThisPhase.add(toStopId)) {
                                stopsToCheck.offer(toStopId);
                            }
                        }
                    }
                }
            }
        }
    }

}