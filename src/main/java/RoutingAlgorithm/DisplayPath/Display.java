package RoutingAlgorithm.DisplayPath;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Map;

import Models.Coordinates;
import Models.Route.RouteResult;
import Models.Route.RouteStepWalk;
import Models.Stop;
import RoutingAlgorithm.DataModels.JourneySegment;
import RoutingAlgorithm.Raptor.BaseStructures;
import RoutingAlgorithm.Utils.FindStop;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class Display extends BaseStructures {
    private TimeUtils timeUtils = new TimeUtils();

    public void printPathForCoordinateFinish(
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
            return;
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
            System.out.println("Destination Coordinates (" + endCoordinates
                    + ") is unreachable");
        } else {
            LinkedList<JourneySegment> path = reconstructPath(bestFinalStopId, roundForBestLastStop);
            printReconstructedPath(path, startCoordinates, startTimeSeconds,
                    bestFinalStopId, arrivalTimeAtFinalStop,
                    endCoordinates, bestArrivalTime, walkTimeFromBestFrinalStop);
        }
    }

    private LinkedList<JourneySegment> reconstructPath(String destinationStopId, int roundToReconstructFrom) {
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

    private void printReconstructedPath(LinkedList<JourneySegment> path,
            Coordinates startCoordinates, int startTimeSeconds,
            String lastTransitStopId, int arrivalTimeAtLastStop,
            Coordinates endCoordinates, int finalTotalArrivalTimeSeconds, int finalWalkTimeSeconds) {

        System.out.println("\n--- Optimal Path ---");

        JourneySegment firstStopSegment = path.peekFirst();
        System.out.println("Walk from Coordinates (" + String.format("%.5f", startCoordinates.getLatitude())
                + ", " + String.format("%.5f", startCoordinates.getLongitude()) + ")"
                + " (start at " + timeUtils.formatTime(startTimeSeconds) + ")"
                + " -> arrive at stop [" + firstStopSegment.arrivalStopIdCurrentSegment + "] at "
                + timeUtils.formatTime(firstStopSegment.arrivalTime));

        for (int i = 1; i < path.size(); i++) {
            JourneySegment seg = path.get(i);
            System.out.println(seg.toString());
        }

        System.out.println("Walk from stop [" + lastTransitStopId + "] (arrive "
                + timeUtils.formatTime(arrivalTimeAtLastStop) + ")"
                + " -> arrive at Coordinates (" + String.format("%.5f", endCoordinates.getLatitude()) + ", "
                + String.format("%.5f", endCoordinates.getLongitude()) + ") at "
                + timeUtils.formatTime(finalTotalArrivalTimeSeconds));
    }

    public RouteResult pathForWalking(
        ArrayList<Stop> destinationStops,
        Coordinates startCoordinates,
        int startTimeSeconds,
        Coordinates endCoordinates,
        int finalWalkTimeSeconds) {
            ///*
            System.out.println("Walk from Coordinates (" + String.format("%.5f", startCoordinates.getLatitude())
                + ", " + String.format("%.5f", startCoordinates.getLongitude()) + ")"
                + " (start at " + timeUtils.formatTime(startTimeSeconds) + ")"
                + " -> arrive at Coordinates (" + String.format("%.5f", endCoordinates.getLatitude()) + ", "
                + String.format("%.5f", endCoordinates.getLongitude()) + ") at "
                + timeUtils.formatTime(finalWalkTimeSeconds));;
            ///*
            RouteResult route = new RouteResult();
            route.addRouteStep(new RouteStepWalk(endCoordinates, finalWalkTimeSeconds, timeUtils.toHourMin(startTimeSeconds)));
        return route;
    }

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
            LinkedList<JourneySegment> path = reconstructPath(bestFinalStopId, roundForBestLastStop);
            //printReconstructedPath(path, startCoordinates, startTimeSeconds, bestFinalStopId, arrivalTimeAtFinalStop,endCoordinates, bestArrivalTime, walkTimeFromBestFrinalStop);
            return reconstructedPathResult(path, startCoordinates, startTimeSeconds, bestFinalStopId, arrivalTimeAtFinalStop, endCoordinates, bestArrivalTime, walkTimeFromBestFrinalStop);
        }
    }


    private RouteResult reconstructedPathResult(LinkedList<JourneySegment> path,
            Coordinates startCoordinates, int startTimeSeconds,
            String lastTransitStopId, int arrivalTimeAtLastStop,
            Coordinates endCoordinates, int finalTotalArrivalTimeSeconds, int finalWalkTimeSeconds) {

        ////System.out.println("\n--- Optimal Path ---");
        RouteResult route = new RouteResult();
        
        JourneySegment firstStopSegment = path.peekFirst();
        ///*
        System.out.println("Walk from Coordinates (" + String.format("%.5f", startCoordinates.getLatitude())
                + ", " + String.format("%.5f", startCoordinates.getLongitude()) + ")"
                + " (start at " + timeUtils.formatTime(startTimeSeconds) + ")"
                + " -> arrive at stop [" + firstStopSegment.arrivalStopIdCurrentSegment + "] at "
                + timeUtils.formatTime(firstStopSegment.arrivalTime));
        ///*
        int firstduration =  (firstStopSegment.arrivalTime - startTimeSeconds)/60;
        route.addRouteStep(new RouteStepWalk(firstStopSegment.arrivalStopIdCurrentSegment, firstduration, timeUtils.toHourMin(startTimeSeconds)));
        for (int i = 1; i < path.size(); i++) {
            JourneySegment seg = path.get(i);
            route.addRouteStep(seg.toRouteStep());
            System.out.println(seg.toString());
        }
        int lastduration =  (finalTotalArrivalTimeSeconds - arrivalTimeAtLastStop)/60;

        route.addRouteStep(new RouteStepWalk(endCoordinates, lastduration, timeUtils.toHourMin(arrivalTimeAtLastStop)));
        ///* 
        System.out.println("Walk from stop [" + lastTransitStopId + "] (arrive "
                + timeUtils.formatTime(arrivalTimeAtLastStop) + ")"
                + " -> arrive at Coordinates (" + String.format("%.5f", endCoordinates.getLatitude()) + ", "
                + String.format("%.5f", endCoordinates.getLongitude()) + ") at "
                + timeUtils.formatTime(finalTotalArrivalTimeSeconds));
        //*/
        

        return route;
    }

}