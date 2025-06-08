package Analysis.RandomPoint;

import Models.Coordinates;

public class UniformRandomStrategy extends RandomPointStrategy {

    public UniformRandomStrategy(Coordinates minPoint, Coordinates maxPoint) {
        super(minPoint, maxPoint);
    }

    @Override
    public Coordinates randomPoint() {
        
        double pointLat = minLat + random.nextDouble()*(maxLat - minLat);
        double pointLon = minLon + random.nextDouble()*(maxLon - minLon);
        return new Coordinates(pointLat, pointLon);
    }
    
}
