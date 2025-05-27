package RoutingAlgorithm.DataModels.Records;

public record StopTime(
    String stopId,
    int arrivalTime,
    int departureTime,
    int stopSequence
) implements Comparable<StopTime> {
    @Override
    public int compareTo(StopTime other) {
        return Integer.compare(this.stopSequence, other.stopSequence);
    }
}