package RoutingAlgorithm.DisplayPath;

import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Route.RouteStepWalk;
import Models.Stop;
import RoutingAlgorithm.DataModels.JourneySegment;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Utils.FindStop;
import RoutingAlgorithm.Utils.Distance.MetersCalculator;
import RoutingAlgorithm.Utils.Time.TimeUtils;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class CoordinatePath extends BaseStructures {
    PathReconstruction pathReconstruction = new PathReconstruction();

    public RouteResult pathForCoordinateFinish(
            List<Stop> destinationStops,
            int maxRoundsUsedByAlgorithm,
            Coordinates startCoordinates,
            int startTimeSeconds,
            Coordinates endCoordinates,
            FindStop findStop) {

        MetersCalculator calc = new MetersCalculator(startCoordinates.getLatitude(), startCoordinates.getLongitude(), endCoordinates.getLatitude(), endCoordinates.getLongitude());
        int bestArrivalTime = startTimeSeconds + (int)calc.getTime();
        String bestFinalStopId = null;
        int arrivalTimeAtFinalStop = INFINITY;
        int walkTimeFromBestFrinalStop = INFINITY;
        int roundForBestLastStop = -1;

        if (earliestArrivalTimes.isEmpty()) {
            return justWalk(startCoordinates, endCoordinates, bestArrivalTime, startTimeSeconds);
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
        }        
        if (bestFinalStopId == null || roundForBestLastStop == -1) {
            return justWalk(startCoordinates, endCoordinates, bestArrivalTime, startTimeSeconds);
        } else {

            LinkedList<JourneySegment> path = pathReconstruction.reconstructPath(bestFinalStopId, roundForBestLastStop);
            boolean onlyWalking = true;
            for (JourneySegment segment : path){
                if (!segment.isTransfer){
                    onlyWalking = false;
                    break;
                }
            }
            if(onlyWalking){
                return justWalk(startCoordinates, endCoordinates, bestArrivalTime, startTimeSeconds);
            }
            
            //printReconstructedPath(path, startCoordinates, startTimeSeconds, bestFinalStopId, arrivalTimeAtFinalStop,endCoordinates, bestArrivalTime, walkTimeFromBestFrinalStop);
            return pathReconstruction.reconstructedPathResult(path, startCoordinates, startTimeSeconds, bestFinalStopId, arrivalTimeAtFinalStop, endCoordinates, bestArrivalTime, walkTimeFromBestFrinalStop);
        }
    }

    private RouteResult justWalk(Coordinates startCoordinates, Coordinates endCoordinates, int bestArrivalTime, int startTimeSeconds){
        TimeUtils timeUtils = new TimeUtils();
        System.err.println("Walk from Coordinates (" + String.format("%.5f", startCoordinates.getLatitude())
                + ", " + String.format("%.5f", startCoordinates.getLongitude()) + ")"
                + " (start at " + timeUtils.formatTime(startTimeSeconds) + ")"
                + " -> arrive at Coordinates (" + String.format("%.5f", endCoordinates.getLatitude()) + ", "
                + String.format("%.5f", endCoordinates.getLongitude()) + ") at "
                + timeUtils.formatTime(bestArrivalTime));
        RouteResult result = new RouteResult();
        result.addRouteStep(new RouteStepWalk(endCoordinates, (bestArrivalTime-startTimeSeconds)/60, timeUtils.toHourMin(startTimeSeconds)));
        return result;
    }
}
