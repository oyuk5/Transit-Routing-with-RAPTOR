package RoutingAlgorithm.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import Models.Coordinates;
import Models.Stop;
import RoutingAlgorithm.DataModels.TransitData;
import RoutingAlgorithm.Utils.Distance.DistanceCalculator;
import RoutingAlgorithm.Utils.Distance.MetersCalculator;
import RoutingAlgorithm.Utils.Walk.Walk;
import RoutingAlgorithm.Utils.Walk.WalkingMeters;

public class FindStop {
    private TransitData transitData;
    private DistanceCalculator distanceCalculator;
    public FindStop(TransitData transitData) {
        this.transitData = transitData;
        

        
    }


    public ArrayList<Stop> CalculateAroundStops(double lat, double lon, double radiusMeters) {
        List<Stop> nearbyStops = transitData.stoplist.stream()
            .filter(stop -> {
                MetersCalculator calculator = new MetersCalculator(
                    lat, lon,
                    stop.getCoordinates().getLatitude(), 
                    stop.getCoordinates().getLongitude()
                );
                return calculator.getDistance() <= radiusMeters;
            })
            .sorted((stop1, stop2) -> {
                MetersCalculator calc1 = new MetersCalculator(
                    lat, lon,
                    stop1.getCoordinates().getLatitude(), 
                    stop1.getCoordinates().getLongitude()
                );
                MetersCalculator calc2 = new MetersCalculator(
                    lat, lon,
                    stop2.getCoordinates().getLatitude(), 
                    stop2.getCoordinates().getLongitude()
                );
                return Double.compare(calc1.getDistance(), calc2.getDistance());
            })
            .collect(Collectors.toList());
            
        return new ArrayList<>(nearbyStops);
    }

    public double CalculateWalkToStop(Stop stop, double lat, double lon) {
        Coordinates stopCoordinates = stop.getCoordinates();
        DistanceCalculator distanceCalculator = new MetersCalculator(lat, lon, stopCoordinates.getLatitude(), stopCoordinates.getLongitude());
        double distance = distanceCalculator.getDistance();
        Walk walk = new WalkingMeters(distance);
        double time = walk.getTime();
        return time;
    }

    public double CalculateWalkToEnd(double lats, double lons, double late, double lone){
        DistanceCalculator distanceCalculator = new MetersCalculator(lats, lons, late, lone);
        double distance = distanceCalculator.getDistance();
        Walk walk = new WalkingMeters(distance);
        double time = walk.getTime();
        return time;
    }
}
