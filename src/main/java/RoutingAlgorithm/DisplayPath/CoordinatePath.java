package RoutingAlgorithm.DisplayPath;

import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Stop;
import RoutingAlgorithm.DataModels.JourneySegment;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Utils.FindStop;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Map;

public class CoordinatePath extends BaseStructures {
    PathReconstruction pathReconstruction = new PathReconstruction();

    public RouteResult pathForCoordinateFinish(
            ArrayList<Stop> destinationStops,
            int maxRoundsUsedByAlgorithm,
            Coordinates startCoordinates,
            int startTimeSeconds,
            Coordinates endCoordinates,
            FindStop findStop) {

        int bestArrivalTime = INFINITY;
        String bestFinalStopId = null;
        int arrivalTimeAtFinalStop = INFINITY;
        int walkTimeFromBestFrinalStop = INFINITY;
        int roundForBestLastStop = -1;

        if (earliestArrivalTimes.isEmpty()) {
            System.out.println(
                    "Destination Coordinates (" + endCoordinates + ") is unreachable (no arrival times recorded).");
            return new RouteResult();
        }

        for (Stop destCandidateStop : destinationStops) {
            String destCandidateStopId = String.valueOf(destCandidateStop.getStopId());
            int bestTimeForCandidate = INFINITY;
            int roundForThisCandidate = -1;

            for (int r = 0; r <= maxRoundsUsedByAlgorithm; r++) {
                Map<String, Integer> timesInRound = earliestArrivalTimes.get(r);
                if (timesInRound != null) {
                    int timeAtStop = timesInRound.getOrDefault(destCandidateStopId, INFINITY);
                    if (timeAtStop < bestTimeForCandidate) {
                        bestTimeForCandidate = timeAtStop;
                        roundForThisCandidate = r;
                    }
                }
            }

            if (bestTimeForCandidate != INFINITY) {
                int walkTimeToFinalCoords = (int) findStop.CalculateWalkToStop(destCandidateStop,
                        endCoordinates.getLatitude(), endCoordinates.getLongitude());
                int arrivalTime = bestTimeForCandidate + walkTimeToFinalCoords;

                if (arrivalTime < bestArrivalTime) {
                    bestArrivalTime = arrivalTime;
                    bestFinalStopId = destCandidateStopId;
                    arrivalTimeAtFinalStop = bestTimeForCandidate;
                    walkTimeFromBestFrinalStop = walkTimeToFinalCoords;
                    for (int r = 0; r <= roundForThisCandidate; r++) {
                        Map<String, Integer> timesInRoundR = earliestArrivalTimes.get(r);
                        if (timesInRoundR != null && timesInRoundR.getOrDefault(bestFinalStopId,
                                INFINITY) == arrivalTimeAtFinalStop) {
                            roundForBestLastStop = r;
                            break;
                        }
                    }
                }
            }
        }        if (bestFinalStopId == null || roundForBestLastStop == -1) {
            System.out.println("Destination Coordinates (" + endCoordinates
                    + ") is unreachable");
            return new RouteResult(); // Return empty route instead of null
        } else {

            LinkedList<JourneySegment> path = pathReconstruction.reconstructPath(bestFinalStopId, roundForBestLastStop);
            //printReconstructedPath(path, startCoordinates, startTimeSeconds, bestFinalStopId, arrivalTimeAtFinalStop,endCoordinates, bestArrivalTime, walkTimeFromBestFrinalStop);
            return pathReconstruction.reconstructedPathResult(path, startCoordinates, startTimeSeconds, bestFinalStopId, arrivalTimeAtFinalStop, endCoordinates, bestArrivalTime, walkTimeFromBestFrinalStop);
        }
    }
}
