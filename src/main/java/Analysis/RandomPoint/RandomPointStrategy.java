package Analysis.RandomPoint;

import Models.Coordinates;

public abstract class RandomPointStrategy implements PointStrategy {

    protected double minLat, minLon, maxLat, maxLon;

    public RandomPointStrategy(Coordinates minPoint, Coordinates maxPoint){
        this.minLat = minPoint.getLatitude();
        this.minLon = minPoint.getLongitude();
        this.maxLat = maxPoint.getLatitude();
        this.maxLon = maxPoint.getLongitude();
    }

    public abstract Coordinates randomPoint();
}
