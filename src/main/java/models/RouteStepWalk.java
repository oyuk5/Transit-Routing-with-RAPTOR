package models;

import java.util.Map;

public class RouteStepWalk extends RouteStep {

    private String mode = "walk";
    private Coordinates to;
    private int duration;
    private String startTime;

    public RouteStepWalk(Coordinates to, int duration, String starTime) {
        this.to = to;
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
                "startTime", startTime
        );
    }

}
