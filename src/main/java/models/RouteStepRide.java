package models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;

import DB.DBManager;

public class RouteStepRide extends RouteStep {

    private RouteDatabaseHelper helper = new RouteDatabaseHelper();

    private String mode = "ride";
    private Coordinates to;
    private int duration;
    private String startTime;
    private String stopName;
    private RouteInfo routeInfo;

    public RouteStepRide(Coordinates to, int duration, String startTime, String arrivalStopName, RouteInfo routeInfo) {
        this.to = to;
        this.duration = duration;
        this.startTime = startTime;
        this.stopName = arrivalStopName;
        this.routeInfo = routeInfo;
    }

    public RouteStepRide(String stop_id, int duration, String startTime, String trip_id) {
        Stop nameAndCoord = helper.getStopNameAndCoordinates(stop_id);
        this.to = nameAndCoord.getCoordinates();
        this.duration = duration;
        this.startTime = startTime;
        this.stopName = nameAndCoord.getName();
        this.routeInfo =helper.getRouteInfo(trip_id);
    }

    @Override
    public Map<String, Object> toJSON() {
        return Map.of(
                "mode", mode,
                "to", to.toJSON(),
                "duration", duration,
                "startTime", startTime,
                "stop", stopName,
                "route", routeInfo.toJSON()
        );
    }

    @Override
    public String getMode() {
        return mode;
    }

    @Override
    public Coordinates getTo() {
        return to;
    }
}
