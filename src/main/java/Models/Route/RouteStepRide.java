package Models.Route;

import java.util.Map;

import Models.Coordinates;
import Models.Stop;

public class RouteStepRide extends RouteStep {

    private RouteDatabaseHelper helper = new RouteDatabaseHelper();

    private String mode = "ride";
    private Coordinates to;
    private int duration;
    private String startTime;
    private String stopName;
    private RouteInfo routeInfo;
    private String trip_id;

    public RouteStepRide(Coordinates to, int duration, String startTime, String arrivalStopName, RouteInfo routeInfo,
            String trip_id) {
        this.to = to;
        this.duration = duration;
        this.startTime = startTime;
        this.stopName = arrivalStopName;
        this.routeInfo = routeInfo;
        this.trip_id = "";
    }

    public RouteStepRide(String stop_id, int duration, String startTime, String trip_id) {
        Stop nameAndCoord = helper.getStopNameAndCoordinates(stop_id);
        this.to = nameAndCoord.getCoordinates();
        this.duration = duration;
        this.startTime = startTime;
        this.stopName = nameAndCoord.getName();
        this.trip_id = trip_id;
        this.routeInfo = helper.getRouteInfo(trip_id);

    }

    @Override
    public Map<String, Object> toJSON() {
        return Map.of(
                "mode", mode,
                "to", to.toJSON(),
                "duration", duration,
                "startTime", startTime,
                "stop", stopName,
                "route", routeInfo.toJSON());
    }
    
    @Override
    public String toString() {
        return "At " + fixTime(startTime) + " ride the transport " + routeInfo.getShortname() + " towards "+ routeInfo.getHeadSign() + " to stop " + stopName + " for " + duration + " minutes.";
    }


    @Override
    public String getMode() {
        return mode;
    }

    @Override
    public Coordinates getTo() {
        return to;
    }

    public String getTripId() {
        return trip_id;
    }

    @Override
    public int getDuration() {
        return duration;
    }

    @Override
    public String getStartTime() {
        // TODO Auto-generated method stub
        return startTime;
    }

}
