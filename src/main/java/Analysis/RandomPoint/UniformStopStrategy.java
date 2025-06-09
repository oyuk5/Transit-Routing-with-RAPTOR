package Analysis.RandomPoint;

import java.util.List;

import Models.Coordinates;
import Models.Stop;

public class UniformStopStrategy extends RandomStopStrategy {

    private double radius;
    public UniformStopStrategy(List<Stop> stoplist, double radius) {
        super(stoplist);
        this.radius = radius;
    }

    public UniformStopStrategy(List<Stop> stoplist) {
        this(stoplist, 0);
    }

    @Override
    public Coordinates randomPoint() {
        Stop randomStop = randomStop();
        Coordinates stopCoordinates = randomStop.getCoordinates();
        double pointLat = stopCoordinates.getLatitude() + (2*random.nextDouble()-1)*(radius);
        double pointLon = stopCoordinates.getLongitude() + random.nextDouble()*(radius);
        return new Coordinates(pointLat, pointLon);
    }

}
