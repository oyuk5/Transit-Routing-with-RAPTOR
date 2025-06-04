package RoutingAlgorithm.Raptor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import Models.Stop;
import RoutingAlgorithm.DataModels.JourneySegment;
import RoutingAlgorithm.DataModels.TransitData;
import RoutingAlgorithm.Utils.Time.TimeUtils;

public class RaptorAlgorithm extends BaseStructures {

    private TimeUtils timeUtils = new TimeUtils();
    private RaptorHeleperMethods raptorHelperMethods;
    private TransitData transitData;
    private int startTimeSeconds = 0;
    private TransfersHandler transfersHandler;
    private ExecutorService routeProcessingThreadPool;
    private final int NUM_THREADS = Runtime.getRuntime().availableProcessors();
    private static boolean ENABLE_MULTITHREADING = true;
    public static void setMultithreadingEnabled(boolean enabled ){
        ENABLE_MULTITHREADING = enabled;
        System.out.println("Multithreading " + (enabled ? "enabled" : "disabled"));
    }
    public static boolean isMultithreadingEnabled() {
        return ENABLE_MULTITHREADING;
    }

    public RaptorAlgorithm( TransitData transitData) {
        this.transitData = transitData;
        this.raptorHelperMethods = new RaptorHeleperMethods(transitData);
        this.transfersHandler = new TransfersHandler(transitData);
    
        this.routeProcessingThreadPool = Executors.newFixedThreadPool(NUM_THREADS);
    }

    public void run(HashMap<Stop, Integer> stopTimes, String departureTime) {
        // Start timing the entire algorithm
        long algorithmStartTime = System.currentTimeMillis();
        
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
            System.out.println("Found " + routesToProcess.size() + " routes serving these stops.");
            if (ENABLE_MULTITHREADING) {
                processRoutesInParallel(k, routesToProcess);
            } else {
                processRoutesSingleThreaded(k, routesToProcess);
            }
            
            System.out.println("Finished processing trips for round " + k + ". Stops updated by trips: "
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
        
        shutdownThreadPool();
        
        long algorithmEndTime = System.currentTimeMillis();
        long totalTime = algorithmEndTime - algorithmStartTime;
        String threadingMode = ENABLE_MULTITHREADING ? "multithreaded" : "single-threaded";
        System.out.println("RAPTOR algorithm completed (" + threadingMode + "): " + totalTime + "ms");
    }
    
    private void processRoutesInParallel(int k, Map<String, Set<String>> routesToProcess) {
        List<Future<?>> futures = new ArrayList<>();
        
        long startTime = System.currentTimeMillis();
        
        // Submit each route processing task to the thread pool
        for (Map.Entry<String, Set<String>> entry : routesToProcess.entrySet()) {
            String routeId = entry.getKey();
            Set<String> markedStopsOnThisRoute = entry.getValue();
            
            Future<?> future = routeProcessingThreadPool.submit(() -> {
                try {
                    Processing processing = new Processing(transitData, startTimeSeconds);
                    processing.processRoute(k, routeId, markedStopsOnThisRoute);
                } catch (Exception e) {
                    System.err.println("Error processing route " + routeId + ": " + e.getMessage());
                }
            });
            
            futures.add(future);
        }
        
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                System.err.println("Error waiting for route processing task: " + e.getMessage());
            }
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("Processed " + routesToProcess.size() + " routes in parallel: " + (endTime - startTime) + "ms");
    }
    
    private void processRoutesSingleThreaded(int k, Map<String, Set<String>> routesToProcess) {
        long startTime = System.currentTimeMillis();
        
        for (Map.Entry<String, Set<String>> entry : routesToProcess.entrySet()) {
            String routeId = entry.getKey();
            Set<String> markedStopsOnThisRoute = entry.getValue();
            
            Processing processing = new Processing(transitData, startTimeSeconds);
            processing.processRoute(k, routeId, markedStopsOnThisRoute);
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("Processed " + routesToProcess.size() + " routes sequentially: " + (endTime - startTime) + "ms");
    }
    
    private void shutdownThreadPool() {
        if (routeProcessingThreadPool != null && !routeProcessingThreadPool.isShutdown()) {
            routeProcessingThreadPool.shutdown();
            try {
                if (!routeProcessingThreadPool.awaitTermination(30, TimeUnit.SECONDS)) {
                    System.err.println("Thread pool did not terminate gracefully, forcing shutdown");
                    routeProcessingThreadPool.shutdownNow();
                }
            } catch (InterruptedException e) {
                System.err.println("Interrupted while waiting for thread pool termination");
                routeProcessingThreadPool.shutdownNow();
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