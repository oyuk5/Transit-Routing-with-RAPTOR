package Models.Route;

import Models.Coordinates;

import java.util.Map;

public abstract class RouteStep {
    public abstract Map<String, Object> toJSON();
    public abstract String getMode();
    public abstract Coordinates getTo();
}
