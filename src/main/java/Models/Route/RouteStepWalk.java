package Models.Route;

import java.util.Map;

import Models.Coordinates;

public class RouteStepWalk extends RouteStep {

    private RouteDatabaseHelper helper = new RouteDatabaseHelper();

    private String mode = "walk";
    private Coordinates to;
    private int duration;
    private String startTime;

    public RouteStepWalk(Coordinates to, int duration, String starTime) {
        this.to = to;
        this.duration = duration;
        this.startTime = starTime;
    }

    public RouteStepWalk(String stopId, int duration, String starTime) {
        try {
            this.to = helper.getStopCoordinates(stopId);
        } catch (Exception e) {
            this.to = new Coordinates(0, 0);
        }

        this.duration = duration;
        this.startTime = starTime;
    }

    @Override
    public Map<String, Object> toJSON() {
        // TODO Auto-generated method stub
        return Map.of(
                "mode", mode,
                "to", to.toJSON(),
                "duration", duration,
                "startTime", startTime);
    }
    public String toString() {
        return ("At " + fixTime(startTime) +" walk to " + to.toString() + " for " + duration + " minutes." );
    }

    @Override
    public String getMode() {
        return mode;
    }

    @Override
    public Coordinates getTo() {
        return to;
    }

    @Override
    public int getDuration() {
        return duration;
    }

    @Override
    public String getStartTime() {
        return startTime;
    }
}
