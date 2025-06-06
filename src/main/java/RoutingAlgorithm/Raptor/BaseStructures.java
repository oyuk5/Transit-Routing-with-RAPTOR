package RoutingAlgorithm.Raptor;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import RoutingAlgorithm.DataModels.JourneySegment;

public class BaseStructures {
    protected static Map<Integer, Map<String, Integer>> earliestArrivalTimes = new ConcurrentHashMap<>();
    protected static Map<Integer, Set<String>> markedStops = new ConcurrentHashMap<>();
    protected static Map<Integer, Map<String, JourneySegment>> predecessors = new ConcurrentHashMap<>();
    
    protected static final Object SYNC_LOCK = new Object();

    public final int MAX_ROUNDS = 50;
    protected final int INFINITY = Integer.MAX_VALUE;

    public static void clearData() {
        synchronized(SYNC_LOCK) {
            earliestArrivalTimes.clear();
            markedStops.clear();
            predecessors.clear();
        }
    }
    
    protected static synchronized void updateArrivalTime(int round, String stopId, int arrivalTime) {
        Map<String, Integer> roundTimes = earliestArrivalTimes.get(round);
        if (roundTimes != null) {
            Integer currentTime = roundTimes.get(stopId);
            if (currentTime == null || arrivalTime < currentTime) {
                roundTimes.put(stopId, arrivalTime);
            }
        }
    }
    
    protected static synchronized void addMarkedStop(int round, String stopId) {
        Set<String> roundMarkedStops = markedStops.get(round);
        if (roundMarkedStops != null) {
            roundMarkedStops.add(stopId);
        }
    }

    protected static synchronized void updatePredecessor(int round, String stopId, JourneySegment predecessor) {
        Map<String, JourneySegment> roundPredecessors = predecessors.get(round);
        if (roundPredecessors != null) {
            roundPredecessors.put(stopId, predecessor);
        }
    }
}