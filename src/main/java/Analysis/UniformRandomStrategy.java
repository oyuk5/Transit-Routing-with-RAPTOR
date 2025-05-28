package Analysis;

import Models.Coordinates;

public class UniformRandomStrategy extends RandomPointStrategy {

    public UniformRandomStrategy(Coordinates minPoint, Coordinates maxPoint) {
        super(minPoint, maxPoint);
        //TODO Auto-generated constructor stub
    }

    @Override
    public Coordinates randomPoint() {
        
        double pointLat = minLat + Math.random()*(maxLat - minLat);
        double pointLon = minLon + Math.random()*(maxLon - minLon);
        return new Coordinates(pointLat, pointLon);
    }
    
}
