package Trips;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Map;

public class DisplayPath extends BaseStructuresForRaptor {
    private Connection connection;
    TimeUtils timeUtils = new TimeUtils();

    public DisplayPath(Connection connection) {
        this.connection = connection;

    }

    protected void printPath(String destinationStopId, int finalRound, String originStopId) {
        int lastRoundRun = earliestArrivalTimes.size() - 1;
        int finalArrivalTime = INFINITY;
        if (lastRoundRun >= 0) {
            finalArrivalTime = earliestArrivalTimes.get(lastRoundRun)
                    .getOrDefault(destinationStopId, INFINITY);
        }

        if (finalArrivalTime == INFINITY) {
            System.out.println("Destination " + destinationStopId + " is unreachable from " + originStopId);
        } else {
            System.out.println("\nEarliest arrival time at " + destinationStopId + ": "
                    + timeUtils.formatTime(finalArrivalTime));
            printAllStats(destinationStopId, lastRoundRun);
        }
    }

    private void printAllStats(String destinationStopId, int finalRound) {
        LinkedList<JourneySegment> path = new LinkedList<>();
        String currentStopId = destinationStopId;
        int currentRound = finalRound;

        int finalTime = earliestArrivalTimes.getOrDefault(finalRound, Collections.emptyMap())
                .getOrDefault(destinationStopId, INFINITY);
        if (finalTime == INFINITY)
            return;

        while (currentRound > 0 &&
                earliestArrivalTimes.getOrDefault(currentRound - 1, Collections.emptyMap())
                        .getOrDefault(destinationStopId, INFINITY) == finalTime) {
            currentRound--;
        }
        System.out.println("Optimal path found in " + currentRound + " rounds (max "
                + (currentRound > 0 ? currentRound - 1 : 0) + " transfers).");

        while (currentStopId != null && currentRound >= 0) {
            Map<String, JourneySegment> roundPredecessors = predecessors.get(currentRound);
            if (roundPredecessors == null) {
                if (currentRound == 0 && earliestArrivalTimes.get(0).containsKey(currentStopId)) {
                    JourneySegment originSegment = predecessors.get(0).get(currentStopId);
                    if (originSegment != null && originSegment.previousStopId == null)
                        path.addFirst(originSegment);
                } else
                    System.err.println("Error: No predecessor data for round " + currentRound);
                break;
            }
            JourneySegment segment = roundPredecessors.get(currentStopId);
            if (segment == null) {
                currentRound--;
                continue;
            } // No predecessor found, move to the previous round

            path.addFirst(segment);
            String previousStop = segment.previousStopId;
            if (previousStop != null) {
                int previousStopTargetArrivalTime = INFINITY;
                if (segment.isTransfer) {
                    int transferDuration = getTransferTime(previousStop, currentStopId);
                    if (transferDuration != INFINITY) {
                        previousStopTargetArrivalTime = segment.arrivalTime - transferDuration;
                    } else {
                        System.err.println("Reconstruction error: Could not determine time for " + previousStop + " -> "
                                + currentStopId);
                        currentStopId = null;
                    }
                } else if (segment.tripId != null) {
                    previousStopTargetArrivalTime = findArrivalTimeInPreviousRounds(previousStop, currentRound);
                }

                if (currentStopId != null && previousStopTargetArrivalTime != INFINITY) {
                    int prevRound = currentRound;
                    while (prevRound >= 0) {
                        int timeAtPrevStopInPrevRound = earliestArrivalTimes
                                .getOrDefault(prevRound, Collections.emptyMap()).getOrDefault(previousStop, INFINITY);
                        if (timeAtPrevStopInPrevRound <= previousStopTargetArrivalTime) {
                            currentRound = prevRound;
                            break;
                        }
                        prevRound--;
                    }
                    if (prevRound < 0) {
                        System.err.println("Reconstruction error: Could not determine round for " + previousStop);
                        currentStopId = null;
                    }
                } else if (currentStopId != null) {
                    System.err.println("Reconstruction error: Could not determine time for " + previousStop);
                    currentStopId = null;
                }
            } else {
                currentRound = -1;
            } // Reached the origin stop
            currentStopId = previousStop;
        }

        // Print the path in reverse order
        System.out.println("\n--- Path ---");
        if (path.isEmpty() && finalTime != INFINITY)
            System.out.println("(Not possible to retrieve path)");
        for (JourneySegment seg : path)
            System.out.println(seg);
        System.out.println("--------------------");
    }

    private int findArrivalTimeInPreviousRounds(String stopId, int maxRound) {
        for (int k = maxRound; k >= 0; k--) {
            int time = earliestArrivalTimes.getOrDefault(k, Collections.emptyMap()).getOrDefault(stopId, INFINITY);
            if (time != INFINITY)
                return time;
        }
        return INFINITY;
    }

    private int getTransferTime(String fromStopId, String toStopId) {
        String sql = "SELECT min_transfer_time FROM transfers WHERE from_stop_id = ? AND to_stop_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, fromStopId);
            pstmt.setString(2, toStopId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int time = rs.getInt("min_transfer_time");
                    return time;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error querying transfer time: " + e.getMessage());
        }
        return INFINITY; // transfer time not found
    }
}
