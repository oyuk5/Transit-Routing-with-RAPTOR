package RoutingAlgorithm.Utils.Distance;

public abstract class DistanceCalculator {
    final double EARTH_RADIUS = 6378.137;

    double haversine(double val) {
        return Math.pow(Math.sin(val / 2), 2);
    }

    public abstract double getDistance();
    abstract void calculateDistance();
}