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
    private RaptorHeleperMethods raptorHelperMethods; 
    private DisplayPath displayPath;

    public RaptorAlgorithm(Connection connection) {
        this.connection = connection;
        this.raptorHelperMethods = new RaptorHeleperMethods(connection);
        this.displayPath = new DisplayPath(connection);
    }

    public void run(String originStopId, String destinationStopId, String departureTimeStr) {
        BaseStructuresForRaptor.clearData();

        try {
            int departureTimeSeconds = timeUtils.timeToSeconds(departureTimeStr);
            System.out.println("Starting RAPTOR search from " + originStopId + " to " + destinationStopId + " at " + departureTimeStr);

            initialize(originStopId, departureTimeSeconds);

            boolean improvedInLastRound = true; 

            // Main RAPTOR loop (k = round number)
            for (int k = 1; k <= MAX_ROUNDS && improvedInLastRound; k++) {
                System.out.println("\n--- Round " + k + " ---");

                Set<String> previousMarkedStops = markedStops.getOrDefault(k - 1, Collections.emptySet());
                if (previousMarkedStops.isEmpty()) {
                    System.out.println("No reachable stops found in previous round " + (k - 1) + ". Stopping.");
                    break; // Algorithm terminates if no stops were reached
                }

                // Initialize this round's data by copying from the previous round
                earliestArrivalTimes.put(k, new HashMap<>(earliestArrivalTimes.get(k - 1)));
                predecessors.put(k, new HashMap<>(predecessors.get(k - 1)));
                markedStops.put(k, new HashSet<>()); 

                // Step 1: Collect routes serving the stops marked in round k-1
                System.out.println("Processing stops marked in round " + (k-1) + ": " + previousMarkedStops.size() + " stops");
                Map<String, Set<String>> routesToProcess = raptorHelperMethods.getRoutesServingStops(previousMarkedStops);
                System.out.println("Found " + routesToProcess.size() + " routes serving these stops.");

                // Step 2: Process trips along these routes
                for (Map.Entry<String, Set<String>> entry : routesToProcess.entrySet()) {
                    String routeId = entry.getKey();
                    // Pass the stops ON THIS ROUTE that were marked in k-1
                    Set<String> markedStopsOnThisRoute = entry.getValue();
                    processRoute(k, routeId, markedStopsOnThisRoute);
                }
                System.out.println("Finished processing trips for round " + k + ". Stops updated by trips: " + markedStops.getOrDefault(k, Collections.emptySet()).size());


                // Step 3: Apply transfers (consider stops from k-1 and newly marked in k)
                System.out.println("Applying transfers for round " + k + "...");
                applyTransfers(k);
                System.out.println("Finished applying transfers for round " + k + ".");

                // Check for improvement 
                improvedInLastRound = raptorHelperMethods.wereAnyTimesImproved(k);
                if (!improvedInLastRound) {
                    System.out.println("No arrival times improved in round " + k + ". Stopping algorithm.");
                } else {
                     int destTimeK = earliestArrivalTimes.get(k).getOrDefault(destinationStopId, INFINITY);
                     int destTimeKminus1 = earliestArrivalTimes.get(k-1).getOrDefault(destinationStopId, INFINITY);
                     if (destTimeK < destTimeKminus1) {
                        System.out.println("  Destination arrival time improved to: " + timeUtils.formatTime(destTimeK));
                     }
                }
            } 

            // Results Processing
            System.out.println("\n--- Search Complete ---");
            displayPath.printPath(destinationStopId, MAX_ROUNDS, originStopId);

        } catch (SQLException e) {
            System.err.println("Database error during RAPTOR execution: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
             System.err.println("Configuration error: " + e.getMessage());
             e.printStackTrace();
        }
    }

    private void initialize(String originStopId, int departureTimeSeconds) throws SQLException, IllegalArgumentException {
        System.out.println("Initializing data structures...");
        Map<String, Integer> initialTimes = new HashMap<>();
        boolean originFound = false;

        // Pre-populate all stops with INFINITY time
        String sql = "SELECT stop_id FROM stops";
        try (Statement stmt = this.connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String stopId = rs.getString("stop_id");
                initialTimes.put(stopId, INFINITY);
                if (stopId.equals(originStopId)) {
                    originFound = true;
                }
            }
        }
        System.out.println("Initialized " + initialTimes.size() + " stops with INFINITY arrival time.");

        if (!originFound) {
            throw new IllegalArgumentException("Origin Stop ID '" + originStopId + "' not found in the 'stops' table.");
        }

        // Set origin stop time and predecessor
        initialTimes.put(originStopId, departureTimeSeconds);
        earliestArrivalTimes.put(0, initialTimes);

        Map<String, JourneySegment> initialPredecessors = new HashMap<>();
        initialPredecessors.put(originStopId, new JourneySegment(null, null, false, departureTimeSeconds));
        predecessors.put(0, initialPredecessors);

        // Mark the origin stop for round 0
        Set<String> initialMarkedStops = new HashSet<>();
        initialMarkedStops.add(originStopId);
        markedStops.put(0, initialMarkedStops);
        System.out.println("Initialization complete. Origin marked.");
    }

   private void processRoute(int k, String routeId, Set<String> markedStopsOnRoute) throws SQLException {
        String sql = "SELECT st.trip_id, st.stop_id, st.stop_sequence, st.arrival_time, st.departure_time " +
                     "FROM stop_times st JOIN trips t ON st.trip_id = t.trip_id " +
                     "WHERE t.route_id = ? " +
                     "ORDER BY st.trip_id, st.stop_sequence";

        try (PreparedStatement pstmt = this.connection.prepareStatement(sql,
                                        ResultSet.TYPE_FORWARD_ONLY, 
                                        ResultSet.CONCUR_READ_ONLY)) { 
            pstmt.setString(1, routeId);
            pstmt.setFetchSize(500); 

            try (ResultSet rs = pstmt.executeQuery()) {
                String currentTripId = null;
                String boardingStopId = null; // Stop where we boarded the current trip
                int earliestArrivalAtBoardingStopKMinus1 = INFINITY; // Arrival time at boarding stop in round k-1

                while (rs.next()) {
                    String tripId = rs.getString("trip_id");
                    String stopId = rs.getString("stop_id");
                    String arrivalTimeStr = rs.getString("arrival_time");
                    String departureTimeStr = rs.getString("departure_time");

                    int arrivalTimeSeconds = timeUtils.timeToSeconds(arrivalTimeStr);
                    int departureTimeSeconds = timeUtils.timeToSeconds(departureTimeStr);

                    // Check if we are starting a new trip in the result set
                    if (!tripId.equals(currentTripId)) {
                        currentTripId = tripId;
                        boardingStopId = null;
                        earliestArrivalAtBoardingStopKMinus1 = INFINITY;
                    }

                    // Can we board at 'stopId'? Only possible if:
                    // 1. We are not already on board this specific trip (boardingStopId == null)
                    // 2. 'stopId' is one of the stops marked in the previous round (k-1) that are on this route
                    // 3. We arrived at 'stopId' in round k-1 early enough to catch the departure
                    if (boardingStopId == null && markedStopsOnRoute.contains(stopId)) {
                        int arrivalAtThisStopKMinus1 = earliestArrivalTimes.getOrDefault(k - 1, Collections.emptyMap())
                                                         .getOrDefault(stopId, INFINITY);

                        if (arrivalAtThisStopKMinus1 != INFINITY && departureTimeSeconds != INFINITY
                            && departureTimeSeconds >= arrivalAtThisStopKMinus1) {
                            boardingStopId = stopId;
                            earliestArrivalAtBoardingStopKMinus1 = arrivalAtThisStopKMinus1; 
                        }
                    }

                    //Update subsequent stops if onboard
                    if (tripId.equals(currentTripId) && boardingStopId != null) {
                        int currentBestArrivalTimeAtStopId_K = earliestArrivalTimes.getOrDefault(k, Collections.emptyMap())
                                                              .getOrDefault(stopId, INFINITY);

                        if (arrivalTimeSeconds != INFINITY && arrivalTimeSeconds < currentBestArrivalTimeAtStopId_K) {
                            earliestArrivalTimes.get(k).put(stopId, arrivalTimeSeconds);
                            markedStops.computeIfAbsent(k, key -> new HashSet<>()).add(stopId);

                            // Create predecessor segment, including the arrival time at boarding stop from k-1
                            JourneySegment pred = new JourneySegment(
                                boardingStopId,                
                                tripId,                          
                                false,                  
                                arrivalTimeSeconds,                
                                earliestArrivalAtBoardingStopKMinus1 
                            );
                            predecessors.computeIfAbsent(k, key -> new HashMap<>()).put(stopId, pred);
                        }
                    } 
                } 
            } 
        } catch (SQLException e) {
            System.err.println("SQL Error processing route " + routeId + ": " + e.getMessage());
        }
   }

    private void applyTransfers(int k) throws SQLException {
        Set<String> initialTransferCandidates = new HashSet<>(markedStops.getOrDefault(k - 1, Collections.emptySet()));
        initialTransferCandidates.addAll(markedStops.getOrDefault(k, Collections.emptySet())); // Stops marked by processRoute

        if (initialTransferCandidates.isEmpty()) {
             return; 
        }
        Queue<String> stopsToCheck = new LinkedList<>(initialTransferCandidates);
        Set<String> processedInThisTransferPhase = new HashSet<>(initialTransferCandidates);

        String sql = "SELECT to_stop_id, min_transfer_time FROM transfers WHERE from_stop_id = ?";

        try (PreparedStatement pstmt = this.connection.prepareStatement(sql)) {
            while (!stopsToCheck.isEmpty()) {
                String fromStopId = stopsToCheck.poll();

                // Get the current best arrival time at the stop 
                int arrivalAtFromStop = earliestArrivalTimes.get(k).getOrDefault(fromStopId, INFINITY);
                if (arrivalAtFromStop == INFINITY) {
                    continue; 
                }

                // Query possible transfers from this stop
                pstmt.setString(1, fromStopId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        String toStopId = rs.getString("to_stop_id");
                        int transferTime = rs.getInt("min_transfer_time"); // Assuming seconds

                        int arrivalAtToStopViaTransfer = arrivalAtFromStop + transferTime;
                        
                        // Get current best known arrival time at stop in round k
                        int currentBestArrivalAtToStop = earliestArrivalTimes.get(k).getOrDefault(toStopId, INFINITY);

                        // Check if this transfer provides a better time
                        if (arrivalAtToStopViaTransfer < currentBestArrivalAtToStop) {
                            earliestArrivalTimes.get(k).put(toStopId, arrivalAtToStopViaTransfer);
                            predecessors.get(k).put(toStopId,
                                    new JourneySegment(fromStopId, null, true, arrivalAtToStopViaTransfer));
                             markedStops.computeIfAbsent(k, key -> new HashSet<>()).add(toStopId);

                            if (processedInThisTransferPhase.add(toStopId)) {
                                stopsToCheck.offer(toStopId);
                            }

                        }
                    } 
                } catch (SQLException e) {
                     System.err.println("SQL Error querying transfers for stop " + fromStopId + ": " + e.getMessage());
                }
            }
        } 
    }
} 