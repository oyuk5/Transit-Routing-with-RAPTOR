package Trips.Utils;
//import org.geotools.referencing.GeodeticCalculator;

public class WalkingTimeCalculator {
    private final double WALKINGSPEED = 5/3.6;
    
    //private GeodeticCalculator calc = new GeodeticCalculator();
    
    public int calculateWalkingTime(double lat1, double lon1, double lat2, double lon2) {
        return (int) Math.round(calculateDistance(lat1, lon1, lat2, lon2) / WALKINGSPEED);
    } 

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        /* 
        calc.setStartingGeographicPoint(lon1, lat1);
        calc.setDestinationGeographicPoint(lon2, lat2);
        return calc.getOrthodromicDistance();
        */
        return 0;
    }
}
