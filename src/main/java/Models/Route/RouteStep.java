package Models.Route;

import java.util.Map;

import Models.Coordinates;

public abstract class RouteStep {
    public abstract Map<String, Object> toJSON();
    public abstract String getMode();
    public abstract Coordinates getTo();
    public abstract int getDuration();
}
