package RoutingAlgorithm.Raptor;

import RoutingAlgorithm.DataModels.JourneySegment;
import RoutingAlgorithm.DataModels.Records.StopTime;
import RoutingAlgorithm.DataModels.Records.Trip;
import RoutingAlgorithm.DataModels.TransitData;

import java.util.*;

public class Processing extends BaseStructures{
    private TransitData transitData;
    private int startTimeSeconds;

    public Processing(TransitData transitData, int startTimeSeconds) {
        this.transitData = transitData;
        this.startTimeSeconds = startTimeSeconds;
    }

    public void processRoute(int k, String routeId, Set<String> markedStopsOnRoute) {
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

}
