package RoutingAlgorithm.DataModels;

import RoutingAlgorithm.DataModels.Records.StopData;
import RoutingAlgorithm.DataModels.Records.Transfer;
import RoutingAlgorithm.Utils.Distance.DistanceCalculator;
import RoutingAlgorithm.Utils.Distance.MetersCalculator;
import RoutingAlgorithm.Utils.Walk.Walk;
import RoutingAlgorithm.Utils.Walk.WalkingMeters;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FootpathTransfersGenerator {

    private  int maxFootpathTransferTime =5 *60;

    private static double WALKING_SPEED_MPS_FOR_BOUNDING_BOX = 5/3.6;
    private static final double METERS_PER_DEGREE_LAT_APPROX = 111000.0;

    public Map<String, Set<Transfer>> generateFootpathTransfers(List<StopData> allStopsDataOriginal) {
        Map<String, Set<Transfer>> footpathGraph = new HashMap<>();

        if (allStopsDataOriginal == null || allStopsDataOriginal.isEmpty()) {
            System.err.println(
                    "stop data is empty.");
            return footpathGraph;
        }
        if (allStopsDataOriginal.size() <5000) {
           maxFootpathTransferTime = 50*60;
        }
        

        List<StopData> allStopsDataSorted = new ArrayList<>(allStopsDataOriginal);
        allStopsDataSorted.sort(Comparator.comparingDouble(StopData::lat));

        double maxDistanceForFootpathMeters = maxFootpathTransferTime * WALKING_SPEED_MPS_FOR_BOUNDING_BOX;
        double approxLatDeltaDegrees = maxDistanceForFootpathMeters / METERS_PER_DEGREE_LAT_APPROX * 1.1;

        for (int i = 0; i < allStopsDataSorted.size(); i++) {
            StopData stopA = allStopsDataSorted.get(i);
            Set<Transfer> transfersFromA = footpathGraph.computeIfAbsent(stopA.id(), k -> new HashSet<>());
            transfersFromA.add(new Transfer(stopA.id(), 0));
            for (int j = i + 1; j < allStopsDataSorted.size(); j++) {
                StopData stopB = allStopsDataSorted.get(j);

                if ((stopB.lat() - stopA.lat()) > approxLatDeltaDegrees) {
                    break;
                }

                double metersPerDegreeLonAtStopA = METERS_PER_DEGREE_LAT_APPROX * Math.cos(Math.toRadians(stopA.lat()));
                if (metersPerDegreeLonAtStopA < 1)
                    metersPerDegreeLonAtStopA = 1;
                double approxLonDeltaDegrees = maxDistanceForFootpathMeters / metersPerDegreeLonAtStopA * 1.1;

                if (Math.abs(stopB.lon() - stopA.lon()) > approxLonDeltaDegrees) {
                    continue;
                }

                DistanceCalculator distanceCalculator = new MetersCalculator(stopA.lat(), stopA.lon(), stopB.lat(), stopB.lon());
                Walk walk = new WalkingMeters(distanceCalculator.getDistance());
                int transferTime = (int) walk.getTime();
                if (transferTime >= 0 && transferTime <= maxFootpathTransferTime) {
                    transfersFromA.add(new Transfer(stopB.id(), transferTime));

                    Set<Transfer> transfersFromB = footpathGraph.computeIfAbsent(stopB.id(), k -> new HashSet<>());
                    transfersFromB.add(new Transfer(stopA.id(), transferTime));

                }
            }
        }
        return footpathGraph;
    }
}