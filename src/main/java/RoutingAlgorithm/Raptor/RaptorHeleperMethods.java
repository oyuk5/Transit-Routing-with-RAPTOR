package RoutingAlgorithm.Raptor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import RoutingAlgorithm.DataModels.TransitData;

public class RaptorHeleperMethods extends BaseStructures {
    private TransitData transitData;

    public RaptorHeleperMethods( TransitData transitData) {
        this.transitData = transitData;
    }

    // Finds all routes serving a given set of stops.
    protected Map<String, Set<String>> getRoutesServingStops(Set<String> stops) {
        Map<String, Set<String>> routeToStopsMap = new HashMap<>();
        if (stops == null || stops.isEmpty()) {
            return routeToStopsMap; // Return empty map if no stops provided
        }

        for (String stopId : stops) {
            Set<String> routesForThisStop = this.transitData.routesServingStops.get(stopId);
            if (routesForThisStop != null) {
                for (String routeId : routesForThisStop) {
                    routeToStopsMap.computeIfAbsent(routeId, k -> new HashSet<>()).add(stopId);
                }
            }
        }
        return routeToStopsMap;
    }

    // Checks if any arrival times were improved in round k compared to k-1.
    protected boolean wereAnyTimesImproved(int k) {
        if (k <= 0 || !earliestArrivalTimes.containsKey(k) || !earliestArrivalTimes.containsKey(k - 1)) {
            return false; // Cannot compare if rounds don't exist
        }
        Map<String, Integer> timesK = earliestArrivalTimes.get(k);
        Map<String, Integer> timesKminus1 = earliestArrivalTimes.get(k - 1);

        for (Map.Entry<String, Integer> entryK : timesK.entrySet()) {
            String stopId = entryK.getKey();
            int timeK = entryK.getValue();
            int timeKminus1 = timesKminus1.getOrDefault(stopId, INFINITY);

            if (timeK < timeKminus1) {
                return true; // Found an improvement
            }
        }
        for (String stopId : timesK.keySet()) {
            if (!timesKminus1.containsKey(stopId) && timesK.get(stopId) != INFINITY) {
                return true; // Reached a new stop
            }
        }

        return false; // No improvement found
    }
}