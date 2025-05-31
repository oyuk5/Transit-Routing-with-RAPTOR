package RoutingAlgorithm.Raptor;

import java.sql.Connection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import Models.Stop;
import RoutingAlgorithm.DataModels.JourneySegment;
import RoutingAlgorithm.DataModels.Records.StopTime;
import RoutingAlgorithm.DataModels.Records.Transfer;
import RoutingAlgorithm.DataModels.Records.Trip;
import RoutingAlgorithm.DataModels.TransitData;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class RaptorAlgorithm extends BaseStructures {

    private Connection connection;
    private TimeUtils timeUtils = new TimeUtils();
    private RaptorHeleperMethods raptorHelperMethods;
    private TransitData transitData;
    private int startTimeSeconds = 0; 

    public RaptorAlgorithm( TransitData transitData) {
        this.connection = connection;
        this.transitData = transitData;
        this.raptorHelperMethods = new RaptorHeleperMethods(transitData);
    }

    public void run(HashMap<Stop, Integer> stopTimes, String departureTime) {
        BaseStructures.clearData();
        this.startTimeSeconds = timeUtils.timeToSeconds(departureTime);

        initialize(stopTimes);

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
            System.out.println(
                    "Processing stops marked in round " + (k - 1) + ": " + previousMarkedStops.size() + " stops");
            Map<String, Set<String>> routesToProcess = raptorHelperMethods
                    .getRoutesServingStops(previousMarkedStops);
            System.out.println("Found " + routesToProcess.size() + " routes serving these stops.");

            // Step 2: Process trips along these routes
            for (Map.Entry<String, Set<String>> entry : routesToProcess.entrySet()) {
                String routeId = entry.getKey();
                // Pass the stops ON THIS ROUTE that were marked in k-1
                Set<String> markedStopsOnThisRoute = entry.getValue();
                processRoute(k, routeId, markedStopsOnThisRoute);
            }
            System.out.println("Finished processing trips for round " + k + ". Stops updated by trips: "
                    + markedStops.getOrDefault(k, Collections.emptySet()).size());

            // Step 3: Apply transfers (consider stops from k-1 and newly marked in k)
            System.out.println("Applying transfers for round " + k + "...");
            applyTransfers(k);
            System.out.println("Finished applying transfers for round " + k + ".");

            // Check for improvement
            improvedInLastRound = raptorHelperMethods.wereAnyTimesImproved(k);
            if (!improvedInLastRound) {
                System.out.println("No arrival times improved in round " + k + ". Stopping algorithm.");
            }         
        }
    }

    private void initialize(HashMap<Stop, Integer> stopTimes) throws IllegalArgumentException {
        Map<String, Integer> initialTimes = new HashMap<>();
        System.out.println(transitData.allStopIds.size() + " stops found in transit data");


        // Pre-populate all stops with INFINITY time
        for (String stopId : transitData.allStopIds) {
            initialTimes.put(stopId, INFINITY);
        }

        System.out.println("Initialized " + initialTimes.size() + " stops with INFINITY arrival time.");

        earliestArrivalTimes.put(0, initialTimes);

        Map<String, JourneySegment> initialPredecessors = new HashMap<>();
        Set<String> initialMarkedStops = new HashSet<>();

        for (Map.Entry<Stop, Integer> entry : stopTimes.entrySet()) {
            Stop stop = entry.getKey();
            String stopId = String.valueOf(stop.getStopId());
            int departureTime = entry.getValue();
            initialMarkedStops.add(stopId);
            initialTimes.put(stopId, departureTime);
            initialPredecessors.put(stopId, new JourneySegment(stopId, departureTime));
        }
        predecessors.put(0, initialPredecessors);
        markedStops.put(0, initialMarkedStops);
    }

    private void processRoute(int k, String routeId, Set<String> markedStopsOnRoute) {
    List<Trip> tripsOnRoute = transitData.routeToTripsMap.getOrDefault(routeId, Collections.emptyList());
    if (tripsOnRoute.isEmpty()) {
        return;
    }

    for (Trip trip : tripsOnRoute) {
        String currentBoardingStopId = null;
        int timeAtBoardingStopBeforeBoarding = INFINITY;
        int actualVehicleDepartureTimeFromBoardingStop = INFINITY;

        for (StopTime stopTime : trip.stopTimes()) {
            String stopId = stopTime.stopId();
            int arrivalTimeAtStopByTrip = stopTime.arrivalTime();
            int departureTimeFromStopByTrip = stopTime.departureTime();

            // Skip invalid stop times where arrival is after departure
            if (arrivalTimeAtStopByTrip > departureTimeFromStopByTrip) {
                continue;
            }

            // Check if we can board at this stop
            if (currentBoardingStopId == null && markedStopsOnRoute.contains(stopId)) {
                int arrivalAtBoardingCandidateOnPreviousRound = earliestArrivalTimes
                        .getOrDefault(k - 1, Collections.emptyMap())
                        .getOrDefault(stopId, INFINITY);

                // Ensure proper time progression and valid boarding
                if (arrivalAtBoardingCandidateOnPreviousRound <= departureTimeFromStopByTrip
                        && departureTimeFromStopByTrip >= startTimeSeconds
                        && arrivalAtBoardingCandidateOnPreviousRound != INFINITY) {
                    
                    currentBoardingStopId = stopId;
                    timeAtBoardingStopBeforeBoarding = arrivalAtBoardingCandidateOnPreviousRound;
                    actualVehicleDepartureTimeFromBoardingStop = departureTimeFromStopByTrip;
                }
            }

            // If we're on board, check if we can improve arrival times
            if (currentBoardingStopId != null) {
                // Ensure arrival time is after departure time from boarding stop
                if (arrivalTimeAtStopByTrip < actualVehicleDepartureTimeFromBoardingStop) {
                    continue;
                }

                int currentBestArrivalTimeAtPhysicalStop_K = earliestArrivalTimes
                        .getOrDefault(k, Collections.emptyMap())
                        .getOrDefault(stopId, INFINITY);

                // Only update if this trip provides a better arrival time
                if (arrivalTimeAtStopByTrip < currentBestArrivalTimeAtPhysicalStop_K) {
                    if (arrivalTimeAtStopByTrip >= actualVehicleDepartureTimeFromBoardingStop &&
                        arrivalTimeAtStopByTrip >= startTimeSeconds) {
                        
                        earliestArrivalTimes.get(k).put(stopId, arrivalTimeAtStopByTrip);
                        markedStops.computeIfAbsent(k, key -> new HashSet<>()).add(stopId);

                        JourneySegment pred = new JourneySegment(
                                currentBoardingStopId,
                                stopId,
                                trip.routeId(),
                                false,
                                arrivalTimeAtStopByTrip,
                                actualVehicleDepartureTimeFromBoardingStop);
                        
                        predecessors.computeIfAbsent(k, key -> new HashMap<>()).put(stopId, pred);
                    }
                }
            }
        }
    }
}

    private void applyTransfers(int k) {
        Set<String> initialTransferCandidates = new HashSet<>(markedStops.getOrDefault(k - 1, Collections.emptySet()));
        initialTransferCandidates.addAll(markedStops.getOrDefault(k, Collections.emptySet())); // Stops marked by
                                                                                               // processRoute

        if (initialTransferCandidates.isEmpty()) {
            return;
        }
        Queue<String> stopsToCheck = new LinkedList<>(initialTransferCandidates);
        Set<String> processedInThisTransferPhase = new HashSet<>(initialTransferCandidates);

        while (!stopsToCheck.isEmpty()) {
            String fromStopId = stopsToCheck.poll();

            // Get the current best arrival time at the stop
            int arrivalAtFromStop = earliestArrivalTimes.get(k).getOrDefault(fromStopId, INFINITY);
            if (arrivalAtFromStop == INFINITY) {
                continue;
            }
            Set<Transfer> possibleTransfers = transitData.footpathGraph.getOrDefault(fromStopId,
                    Collections.emptySet());
            // Query possible transfers from this stop
            for (Transfer transfer : possibleTransfers) {

                String toStopId = transfer.toStopId();
                int transferTime = transfer.transferTime();

                int arrivalAtToStopViaTransfer = arrivalAtFromStop + transferTime;

                // Get current best known arrival time at stop in round k
                int currentBestArrivalAtToStop = earliestArrivalTimes.get(k).getOrDefault(toStopId, INFINITY);

                // Check if this transfer provides a better time
                if (arrivalAtToStopViaTransfer < currentBestArrivalAtToStop) {
                    earliestArrivalTimes.get(k).put(toStopId, arrivalAtToStopViaTransfer);
                    predecessors.get(k).put(toStopId,
                            new JourneySegment(fromStopId, toStopId, null, true, arrivalAtToStopViaTransfer,
                                    arrivalAtFromStop));
                    markedStops.computeIfAbsent(k, key -> new HashSet<>()).add(toStopId);

                    if (processedInThisTransferPhase.add(toStopId)) {
                        stopsToCheck.offer(toStopId);
                    }

                }

            }
        }
    }
}