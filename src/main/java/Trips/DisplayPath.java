package Trips; 

import java.util.LinkedList;
import java.util.Map;

import Trips.Utils.TimeUtils;

public class DisplayPath extends BaseStructuresForRaptor {
    private TimeUtils timeUtils = new TimeUtils();

    public void printPath(String destinationStopId, int maxRoundsUsedByAlgorithm, String originStopId) {
        int finalArrivalTime = INFINITY;
        int roundWithFinalArrivalTime = -1;

        if (earliestArrivalTimes.isEmpty()) {
            // calculateTimeFromCoordinatesToCoordinates
            return;
        }

        // find the earliest arrival time at the destination stop across all rounds
        for (int r = 0; r <= maxRoundsUsedByAlgorithm; r++) {
            Map<String, Integer> timesInRound = earliestArrivalTimes.get(r);
            if (timesInRound == null) {
                continue;
            }
            int timeAtDest = timesInRound.getOrDefault(destinationStopId, INFINITY);
            if (timeAtDest < finalArrivalTime) {
                finalArrivalTime = timeAtDest;
                roundWithFinalArrivalTime = r;
            }

        }

        // find the earliest round with the final arrival time
        if (finalArrivalTime != INFINITY) {
            for (int r = 0; r <= roundWithFinalArrivalTime; r++) {
                Map<String, Integer> timesInRound = earliestArrivalTimes.get(r);
                if (timesInRound != null
                        && timesInRound.getOrDefault(destinationStopId, INFINITY) == finalArrivalTime) {
                    roundWithFinalArrivalTime = r;
                    break;
                }
            }
        }

        if (roundWithFinalArrivalTime == -1) {
            System.out.println("Destination " + destinationStopId + " is unreachable from " + originStopId);
        } else {
            System.out.println("\nEarliest arrival time at " + destinationStopId + ": "
                    + timeUtils.formatTime(finalArrivalTime) + " (path reconstruction from round "
                    + roundWithFinalArrivalTime + ")");
            reconstructAndPrintPath(destinationStopId, roundWithFinalArrivalTime, originStopId);
        }
    }

    private void reconstructAndPrintPath(String destinationStopId, int roundToReconstructFrom, String originStopId) {
        LinkedList<JourneySegment> path = new LinkedList<>();
        String currentStopToTraceBack = destinationStopId;
        int currentRoundForPred = roundToReconstructFrom;

        // reconstruct the path backwards
        while (currentStopToTraceBack != null) {
            if (currentRoundForPred < 0) {
                System.err.println("Reconstruction error: Round became negative before reaching origin for stop "
                        + currentStopToTraceBack);
                path.clear();
                break;
            }

            Map<String, JourneySegment> predecessorsInRound = predecessors.get(currentRoundForPred);
            if (predecessorsInRound == null) {
                System.err.println("Reconstruction error: No predecessor map for round " + currentRoundForPred);
                path.clear();
                break;
            }
            JourneySegment segment = predecessorsInRound.get(currentStopToTraceBack);

            if (segment == null) {
                System.err.println("Reconstruction error: No predecessor found for stop " + currentStopToTraceBack
                        + " in round " + currentRoundForPred + ". Path may be incomplete.");
                path.clear();
                break;
            }
            // check if the stop was reached in the previous round
            if (earliestArrivalTimes.containsKey(currentRoundForPred) &&
                    earliestArrivalTimes.containsKey(currentRoundForPred - 1) &&
                    earliestArrivalTimes.get(currentRoundForPred)
                            .get(currentStopToTraceBack) == earliestArrivalTimes.get(currentRoundForPred - 1)
                                    .get(currentStopToTraceBack)) {

                currentRoundForPred--;
                continue;
            }

            path.addFirst(segment);

            currentStopToTraceBack = segment.previousStopId;

            if (currentStopToTraceBack == null) { // reached the origin stop
                break;
            }

            // check if the segment is a transfer
            if (!segment.isTransfer) {
                currentRoundForPred--;
            }
        }

        System.out.println("\n--- Optimal Path ---");
            for (JourneySegment seg : path) {
                System.out.println(seg.toString()); 
            }
        

    }
}