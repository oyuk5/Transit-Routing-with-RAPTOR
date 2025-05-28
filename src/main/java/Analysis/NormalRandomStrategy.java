package Analysis;

import java.util.Random;

import Models.Coordinates;

public class NormalRandomStrategy extends RandomPointStrategy {

    private double centerLat, centerLon;
    private double std;

    private Random random = new Random();

    public NormalRandomStrategy(Coordinates minPoint, Coordinates maxPoint) {
        super(minPoint, maxPoint);
        this.centerLat = (minLat + maxLat)/2;
        this.centerLon = (minLon + maxLon)/2;
        this.std = 0.2;
    }
    public NormalRandomStrategy(Coordinates minPoint, Coordinates maxPoint, double std) {
        super(minPoint, maxPoint);
        this.centerLat = (minLat + maxLat)/2;
        this.centerLon = (minLon + maxLon)/2;
        this.std = std;
    }

    @Override
    public Coordinates randomPoint() {
        
        double x = std * random.nextGaussian();
        double y = std * random.nextGaussian();
        double lat = centerLat + x*(maxLat-minLat);
        double lon = centerLon + y*(maxLon-minLon);

        return new Coordinates(lat, lon);
    }

}
