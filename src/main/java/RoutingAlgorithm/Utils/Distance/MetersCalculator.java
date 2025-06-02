package RoutingAlgorithm.Utils.Distance;

import RoutingAlgorithm.Utils.Walk.Walk;
import RoutingAlgorithm.Utils.Walk.WalkingMeters;

public class MetersCalculator extends DistanceCalculator {
    private double distance;
    private double startLat;
    private double startLong;
    private double endLat;
    private double endLong;

    public MetersCalculator(double startLat, double startLong, double endLat, double endLong) {
        this.startLat = startLat;
        this.startLong = startLong;
        this.endLat = endLat;
        this.endLong = endLong;
        calculateDistance();
    }

    void calculateDistance() {

        double dLat = Math.toRadians((endLat - startLat));
        double dLong = Math.toRadians((endLong - startLong));

        startLat = Math.toRadians(startLat);
        endLat = Math.toRadians(endLat);

        double a = haversine(dLat) + Math.cos(startLat) * Math.cos(endLat) * haversine(dLong);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        distance = EARTH_RADIUS * c * 1000;
    }

    public double getDistance() {
        return distance;
    }

    //Create 2 objects to get time between 2 points (: :)
    public double getTime(){
        Walk walk = new WalkingMeters(getDistance());
        double time = walk.getTime();
        return time;
    }

}
