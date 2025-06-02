package RoutingAlgorithm.Raptor;

import java.sql.Connection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import Models.Stop;
import RoutingAlgorithm.DataModels.JourneySegment;
import RoutingAlgorithm.DataModels.TransitData;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class RaptorAlgorithm extends BaseStructures {

    private Connection connection;
    private TimeUtils timeUtils = new TimeUtils();
    private RaptorHeleperMethods raptorHelperMethods;
    private TransitData transitData;
    private int startTimeSeconds = 0;
    private TransfersHandler transfersHandler;

    public RaptorAlgorithm( TransitData transitData) {
        this.connection = connection;
        this.transitData = transitData;
        this.raptorHelperMethods = new RaptorHeleperMethods(transitData);
        this.transfersHandler = new TransfersHandler(transitData);
    }

    public void run(HashMap<Stop, Integer> stopTimes, String departureTime) {
        BaseStructures.clearData();
        this.startTimeSeconds = timeUtils.timeToSeconds(departureTime);

        initialize(stopTimes);

        boolean improvedInLastRound = true;

        // Main RAPTOR loop (k = round number)
        for (int k = 1; k <= MAX_ROUNDS && improvedInLastRound; k++) {
            System.err.println("\n--- Round " + k + " ---");

            Set<String> previousMarkedStops = markedStops.getOrDefault(k - 1, Collections.emptySet());
            if (previousMarkedStops.isEmpty()) {
                System.err.println("No reachable stops found in previous round " + (k - 1) + ". Stopping.");
                break; // Algorithm terminates if no stops were reached
            }

            // Initialize this round's data by copying from the previous round
            earliestArrivalTimes.put(k, new HashMap<>(earliestArrivalTimes.get(k - 1)));
            predecessors.put(k, new HashMap<>(predecessors.get(k - 1)));
            markedStops.put(k, new HashSet<>());

            // Step 1: Collect routes serving the stops marked in round k-1
            System.err.println(
                    "Processing stops marked in round " + (k - 1) + ": " + previousMarkedStops.size() + " stops");
            Map<String, Set<String>> routesToProcess = raptorHelperMethods
                    .getRoutesServingStops(previousMarkedStops);
            System.err.println("Found " + routesToProcess.size() + " routes serving these stops.");

            // Step 2: Process trips along these routes
            for (Map.Entry<String, Set<String>> entry : routesToProcess.entrySet()) {
                String routeId = entry.getKey();
                // Pass the stops ON THIS ROUTE that were marked in k-1
                Set<String> markedStopsOnThisRoute = entry.getValue();
                Processing processing = new Processing(transitData, startTimeSeconds);
                processing.processRoute(k, routeId, markedStopsOnThisRoute);
            }
            System.err.println("Finished processing trips for round " + k + ". Stops updated by trips: "
                    + markedStops.getOrDefault(k, Collections.emptySet()).size());

            // Step 3: Apply transfers (consider stops from k-1 and newly marked in k)
            System.err.println("Applying transfers for round " + k + "...");
            transfersHandler.applyTransfers(k);
            System.err.println("Finished applying transfers for round " + k + ".");

            // Check for improvement
            improvedInLastRound = raptorHelperMethods.wereAnyTimesImproved(k);
            if (!improvedInLastRound) {
                System.err.println("No arrival times improved in round " + k + ". Stopping algorithm.");
            }
        }
    }

    private void initialize(HashMap<Stop, Integer> stopTimes) throws IllegalArgumentException {
        Map<String, Integer> initialTimes = new HashMap<>();
        System.err.println(transitData.allStopIds.size() + " stops found in transit data");


        // Pre-populate all stops with INFINITY time
        for (String stopId : transitData.allStopIds) {
            initialTimes.put(stopId, INFINITY);
        }

        System.err.println("Initialized " + initialTimes.size() + " stops with INFINITY arrival time.");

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
}