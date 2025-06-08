package RoutingAlgorithm.DataModels.Records;

import java.util.List;

public record Trip(
        String routeId,
        String tripId,
        String serviceId,
        List<StopTime> stopTimes) {
}
