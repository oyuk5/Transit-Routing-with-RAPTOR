package RoutingAlgorithm.DisplayPath;

import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Route.RouteStepWalk;
import RoutingAlgorithm.DataModels.JourneySegment;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Utils.Time.TimeUtils;

import java.util.LinkedList;
import java.util.Map;

public class PathReconstruction extends BaseStructures {
    TimeUtils timeUtils = new TimeUtils();


    public LinkedList<JourneySegment> reconstructPath(String destinationStopId, int roundToReconstructFrom) {
        LinkedList<JourneySegment> path = new LinkedList<>();
        String currentStopToTraceBack = destinationStopId;
        int currentRoundForPred = roundToReconstructFrom;

        while (currentStopToTraceBack != null) {
            if (currentRoundForPred < 0) {
                System.err.println("Reconstruction error: Round became negative for stop " + currentStopToTraceBack);
                return null;
            }

            Map<String, JourneySegment> predecessorsInRound = predecessors.get(currentRoundForPred);
            if (predecessorsInRound == null) {
                System.err.println("Reconstruction error: No predecessor map for round " + currentRoundForPred);
                return null;
            }

            JourneySegment segment = predecessorsInRound.get(currentStopToTraceBack);

            if (segment == null) {
                if (currentRoundForPred > 0 &&
                        earliestArrivalTimes.get(currentRoundForPred)
                                .get(currentStopToTraceBack) == earliestArrivalTimes.get(currentRoundForPred - 1)
                                .get(currentStopToTraceBack)) {
                    currentRoundForPred--;
                    continue;
                }
                return null;
            }

            path.addFirst(segment);
            currentStopToTraceBack = segment.previousStopId;

            if (currentStopToTraceBack == null)
                break;

            if (!segment.isTransfer) {
                currentRoundForPred--;
            }
        }
        return path;
    }

    public void printReconstructedPath(LinkedList<JourneySegment> path, Coordinates startCoordinates, int startTimeSeconds, String lastTransitStopId, int arrivalTimeAtLastStop, Coordinates endCoordinates, int finalTotalArrivalTimeSeconds, int finalWalkTimeSeconds) {
        System.err.println("\n--- Optimal Path ---");

        JourneySegment firstStopSegment = path.peekFirst();
        System.err.println("Walk from Coordinates (" + String.format("%.5f", startCoordinates.getLatitude())
                + ", " + String.format("%.5f", startCoordinates.getLongitude()) + ")"
                + " (start at " + timeUtils.formatTime(startTimeSeconds) + ")"
                + " -> arrive at stop [" + firstStopSegment.arrivalStopIdCurrentSegment + "] at "
                + timeUtils.formatTime(firstStopSegment.arrivalTime));

        for (int i = 1; i < path.size(); i++) {
            JourneySegment seg = path.get(i);
            System.err.println(seg.toString());
        }

        System.err.println("Walk from stop [" + lastTransitStopId + "] (arrive "
                + timeUtils.formatTime(arrivalTimeAtLastStop) + ")"
                + " -> arrive at Coordinates (" + String.format("%.5f", endCoordinates.getLatitude()) + ", "
                + String.format("%.5f", endCoordinates.getLongitude()) + ") at "
                + timeUtils.formatTime(finalTotalArrivalTimeSeconds));
    }

    public RouteResult reconstructedPathResult(LinkedList<JourneySegment> path,
                                                Coordinates startCoordinates, int startTimeSeconds,
                                                String lastTransitStopId, int arrivalTimeAtLastStop,
                                                Coordinates endCoordinates, int finalTotalArrivalTimeSeconds, int finalWalkTimeSeconds) {

        ////System.err.println("\n--- Optimal Path ---");
        RouteResult route = new RouteResult();

        JourneySegment firstStopSegment = path.peekFirst();

        System.err.println("Walk from Coordinates (" + String.format("%.5f", startCoordinates.getLatitude())
                + ", " + String.format("%.5f", startCoordinates.getLongitude()) + ")"
                + " (start at " + timeUtils.formatTime(startTimeSeconds) + ")"
                + " -> arrive at stop [" + firstStopSegment.arrivalStopIdCurrentSegment + "] at "
                + timeUtils.formatTime(firstStopSegment.arrivalTime));

        int firstduration =  (firstStopSegment.arrivalTime - startTimeSeconds)/60;
        route.addRouteStep(new RouteStepWalk(firstStopSegment.arrivalStopIdCurrentSegment, firstduration, timeUtils.toHourMin(startTimeSeconds)));
        for (int i = 1; i < path.size(); i++) {
            JourneySegment seg = path.get(i);
            route.addRouteStep(seg.toRouteStep());
            System.err.println(seg.toString());
        }
        int lastduration =  (finalTotalArrivalTimeSeconds - arrivalTimeAtLastStop)/60;

        route.addRouteStep(new RouteStepWalk(endCoordinates, lastduration, timeUtils.toHourMin(arrivalTimeAtLastStop)));

        System.err.println("Walk from stop [" + lastTransitStopId + "] (arrive "
                + timeUtils.formatTime(arrivalTimeAtLastStop) + ")"
                + " -> arrive at Coordinates (" + String.format("%.5f", endCoordinates.getLatitude()) + ", "
                + String.format("%.5f", endCoordinates.getLongitude()) + ") at "
                + timeUtils.formatTime(finalTotalArrivalTimeSeconds));



        return route;
    }
}
