package models;

import java.util.Map;

public class RouteStepRide extends RouteStep {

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

}
