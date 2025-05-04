package Trips;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Map;

import Trips.Utils.TimeUtils;

public class DisplayPath extends BaseStructuresForRaptor {
    private Connection connection;
    TimeUtils timeUtils = new TimeUtils();

    public DisplayPath(Connection connection) {
        this.connection = connection;
    }

    protected void printPath(String destinationStopId, int finalRound, String originStopId) {
        // Find the earliest round the destination was reached with the final time
        int finalArrivalTime = INFINITY;
        int actualFinalRound = -1;

        for (int r = 0; r <= finalRound; r++) {
            int timeAtDestInRoundR = earliestArrivalTimes.getOrDefault(r, Collections.emptyMap())
                    .getOrDefault(destinationStopId, INFINITY);
            if (timeAtDestInRoundR != INFINITY) {
                if (finalArrivalTime == INFINITY || timeAtDestInRoundR < finalArrivalTime) {
                    finalArrivalTime = timeAtDestInRoundR;
                    actualFinalRound = r;
                }
            }
        }

        if (finalArrivalTime == INFINITY) {
            System.out.println("Destination " + destinationStopId + " is unreachable from " + originStopId);
        } else {
            System.out.println("\nEarliest arrival time at " + destinationStopId + ": "
                    + timeUtils.formatTime(finalArrivalTime) + " (found in round " + actualFinalRound + ")");
            printAllStats(destinationStopId, actualFinalRound, originStopId);
        }
    }

    private void printAllStats(String destinationStopId, int finalRound, String originStopId) {
        LinkedList<JourneySegment> path = new LinkedList<>();
        String currentStopId = destinationStopId;
        int currentRound = finalRound; // Start from the round where the optimal time was first achieved

        System.out.println("Reconstructing path (max " + currentRound + " legs including potential initial wait)...");

        while (currentStopId != null && currentRound >= 0) {
            Map<String, JourneySegment> roundPredecessors = predecessors.get(currentRound);

            if (roundPredecessors == null || !roundPredecessors.containsKey(currentStopId)) {
                if (currentRound > 0) {
                    int timeThisRound = earliestArrivalTimes.getOrDefault(currentRound, Collections.emptyMap())
                            .getOrDefault(currentStopId, INFINITY);
                    int timePrevRound = earliestArrivalTimes.getOrDefault(currentRound - 1, Collections.emptyMap())
                            .getOrDefault(currentStopId, INFINITY);

                    if (timeThisRound != INFINITY && timeThisRound == timePrevRound) {
                        currentRound--;
                        continue;
                    } else {
                        System.err.println("Reconstruction error: No predecessor found for stop " + currentStopId
                                + " in round " + currentRound + " and time didn't match previous round.");
                        currentStopId = null;
                        break;
                    }
                } else if (currentRound == 0 && predecessors.get(0) != null
                        && predecessors.get(0).containsKey(currentStopId)) {
                    // Special case: We might be looking for the origin segment in round 0
                    JourneySegment segment = predecessors.get(0).get(currentStopId);
                    if (segment != null && segment.previousStopId == null) {
                        path.addFirst(segment);
                        currentStopId = null;
                        break;
                    } else {
                        System.err.println("Reconstruction error: Issue with origin segment for " + currentStopId
                                + " in round 0.");
                        currentStopId = null;
                        break;
                    }
                } else {
                    System.err.println("Reconstruction error: No predecessor data found for stop " + currentStopId
                            + " in round " + currentRound);
                    currentStopId = null;
                    break;
                }
            }

            JourneySegment segment = roundPredecessors.get(currentStopId);
            path.addFirst(segment); // Add the segment that led TO currentStopId
            String previousStopId = segment.previousStopId;

            if (previousStopId == null) {
                currentStopId = null;
            } else {
                // Determine the round to continue searching from for the previousStopId
                if (segment.isTransfer) {
                    int transferDuration = getTransferTime(previousStopId, currentStopId);
                    if (transferDuration == INFINITY) {
                        System.err.println("Reconstruction error: Could not find transfer time from " + previousStopId
                                + " to " + currentStopId);
                        currentStopId = null;
                        break;
                    }
                    int requiredArrivalTimeAtPrev = segment.arrivalTime - transferDuration;
                    int foundRound = -1;
                    for (int r = currentRound; r >= 0; r--) {
                        int timeAtPrevInR = earliestArrivalTimes.getOrDefault(r, Collections.emptyMap())
                                .getOrDefault(previousStopId, INFINITY);
                        if (timeAtPrevInR <= requiredArrivalTimeAtPrev) {
                            foundRound = r;
                            break;
                        }
                    }
                    if (foundRound == -1) {
                        System.err.println("Reconstruction error: Could not find valid previous state for transfer to "
                                + currentStopId + " from " + previousStopId + "(req time <="
                                + timeUtils.formatTime(requiredArrivalTimeAtPrev) + ")");
                        currentStopId = null;
                        break;
                    }
                    currentRound = foundRound; // Continue searching from this round

                } else {
                    currentRound--; // Directly go to the previous round
                }
                currentStopId = previousStopId; // Move to the previous stop for the next iteration
            }
        }

        // Print the path
        System.out.println("\n--- Optimal Path ---");
        if (path.isEmpty() && finalRound >= 0) { // Check if path is empty but destination was reachable
            int finalTimeCheck = earliestArrivalTimes.getOrDefault(finalRound, Collections.emptyMap())
                    .getOrDefault(destinationStopId, INFINITY);
            System.out.println("(Error during path reconstruction, could not retrieve path details)");
        } else if (path.isEmpty()) {
            System.out.println("(No path found or destination unreachable)");
        } else {
            String lastStopId = null;
            for (JourneySegment seg : path) {
                String stopContext = "Unknown";
                if (!path.getLast().equals(seg)) {
                    int nextIndex = path.indexOf(seg) + 1;
                    if (nextIndex < path.size()) {
                        stopContext = path.get(nextIndex).previousStopId; // The next segment starts where this one
                                                                          // ended
                    }
                } else {
                    stopContext = destinationStopId; // The last segment arrives at the destination
                }
                System.out
                        .println(seg.toStringWithPathContext(seg.previousStopId == null ? originStopId : stopContext));
            }
        }
        System.out.println("--------------------");
    }

    private int getTransferTime(String fromStopId, String toStopId) {
        if (fromStopId.equals(toStopId)) {
            return 0;
        }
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