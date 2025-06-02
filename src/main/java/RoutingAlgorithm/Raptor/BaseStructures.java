package RoutingAlgorithm.Raptor;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import RoutingAlgorithm.DataModels.JourneySegment;

public class BaseStructures {
    protected static Map<Integer, Map<String, Integer>> earliestArrivalTimes = new HashMap<>();
    protected static Map<Integer, Set<String>> markedStops = new HashMap<>();
    protected static Map<Integer, Map<String, JourneySegment>> predecessors = new HashMap<>();
    

    public final int MAX_ROUNDS = 50;
    protected final int INFINITY = Integer.MAX_VALUE;

    public static void clearData() {
        earliestArrivalTimes.clear();
        markedStops.clear();
        predecessors.clear();
    }
}