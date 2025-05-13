package Trips.Utils;
//import org.geotools.referencing.GeodeticCalculator;

public class WalkingTimeCalculator {
    private final double WALKINGSPEED = 5/3.6;
    private final double EARTH_RADIUS = 6378137; // in m;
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
        double dlat = toRad(Math.abs(lat2-lat1));
        double dlon = toRad(Math.abs(lon2-lon1));
        double latrad1 = toRad(lat1);
        double latrad2 = toRad(lat2);

        double haverres = haversine(dlat) + Math.cos(latrad1) * Math.cos(latrad2) * haversine(dlon);
        double resangle = reversehaversine(haverres);
        return toMeters(resangle);
    }

    private double haversine(double rad){
        return (1 - (Math.cos(rad)))/2;
    }

    private double reversehaversine(double rad){
        return Math.acos(1 - (2 * rad)); 
    }

    private double toRad(double angle){
        return angle/180 * Math.PI;
    }
    private double toAngle(double rad){
        return rad / Math.PI * 180;
    }

    private double toMeters(double rad){
        return rad*EARTH_RADIUS;
    }
}
