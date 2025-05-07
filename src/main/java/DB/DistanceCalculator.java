package DB;

public abstract class DistanceCalculator {
    final double EARTH_RADIUS = 6378.137;

    double haversine(double val) {
        return Math.pow(Math.sin(val / 2), 2);
    }

    abstract double getDistance();
    abstract void calculateDistance();
}


class MetersCalculator extends DistanceCalculator {
    private double distance;
    private double startLat;
    private double startLong;
    private double endLat;
    private double endLong;

    public MetersCalculator(double startLat, double startLong, double endLat, double endLong){
        this.startLat = startLat;
        this.startLong = startLong;
        this.endLat = endLat;
        this.endLong = endLong;
        calculateDistance();
    }

     void calculateDistance() {

        double dLat =  Math.toRadians((endLat - startLat));
        double dLong =  Math.toRadians((endLong - startLong));

        startLat =  Math.toRadians(startLat);
        endLat =  Math.toRadians(endLat);

        double a = haversine(dLat) + Math.cos(startLat) * Math.cos(endLat) * haversine(dLong);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        distance = EARTH_RADIUS * c * 1000;
    }

    double getDistance(){
        return distance;
    }

}


class KilometersCalculator extends DistanceCalculator {
    private double distance;
    private double startLat;
    private double startLong;
    private double endLat;
    private double endLong;

    public KilometersCalculator(double startLat, double startLong, double endLat, double endLong){
        this.startLat = startLat;
        this.startLong = startLong;
        this.endLat = endLat;
        this.endLong = endLong;
        calculateDistance();
    }

    public void calculateDistance() {

        double dLat =  Math.toRadians((endLat - startLat));
        double dLong =  Math.toRadians((endLong - startLong));
        startLat =  Math.toRadians(startLat);
        endLat =  Math.toRadians(endLat);

        double a = haversine(dLat) + Math.cos(startLat) * Math.cos(endLat) * haversine(dLong);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        distance = EARTH_RADIUS * c;
    }

    double getDistance(){
        return distance;
    }
}